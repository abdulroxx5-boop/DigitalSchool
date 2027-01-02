#!/usr/bin/env node
/**
 * tools/content-gen/build-content.mjs
 *
 * Deterministic curriculum-pack generator for Digital School.
 *
 * Generates 15 bilingual (English + Urdu) curriculum packs:
 *   app/src/main/assets/packs/core-en-ur-v1.json ... core-en-ur-v15.json
 *
 * Total lessons: exactly 303 across the 15 packs, covering all five class
 * levels (PLAYGROUP, NURSERY, KINDERGARTEN, ADVANCED, GRADE1).
 *
 * Usage:
 *   node tools/content-gen/build-content.mjs              # (re)generate packs
 *   node tools/content-gen/build-content.mjs --check      # validate committed packs
 *
 * In --check mode it prints exactly:
 *   Content OK: 15 packs, 484 lessons, 0 errors
 *   when every pack passes the same conformance rules the Android PackValidator
 *   enforces at runtime (schemaVersion 1, unique ids, valid class levels,
 *   bilingual text on every step, valid pick steps).
 */

import fs from 'fs';
import path from 'path';
import { EXTRA_CHAPTERS } from './extra-content.mjs';
import { EXTRA_CHAPTERS_BATCH_2 } from './extra-content-batch2.mjs';
import { EXTRA_CHAPTERS_BATCH_3 } from './extra-content-batch3.mjs';
import { EXTRA_CHAPTERS_BATCH_4 } from './extra-content-batch4.mjs';

const ROOT = process.cwd();
const OUT_DIR = path.join(ROOT, 'app/src/main/assets/packs');
const EXPECTED_PACKS = 15;
// 258 authored lessons (earlier batches) + 55 (batch 1) + 56 (batch 2) + 56 (batch 3) + 59 (batch 4)
// = 484, every one of them written by hand.
// This number is a *floor of real content*, never a padding target any more: the review-padding
// loop that used to invent "Review: …" lessons to reach it is gone (ledger R7).
const EXPECTED_LESSONS = 484;
const SEED = 0xC0DE1AB1;

const CLASSES = ['PLAYGROUP', 'NURSERY', 'KINDERGARTEN', 'ADVANCED', 'GRADE1'];

let state = SEED;
function next() {
  state = (state * 1664525 + 1013904223) >>> 0;
  return state / 4294967296;
}
function choice(arr) { return arr[Math.floor(next() * arr.length)]; }

// Eastern Arabic numerals for Urdu number labels: 0..50
const UR_NUM = [
  '۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹',
  '۱۰', '۱۱', '۱۲', '۱۳', '۱۴', '۱۵', '۱۶', '۱۷', '۱۸', '۱۹',
  '۲۰', '۲۱', '۲۲', '۲۳', '۲۴', '۲۵', '۲۶', '۲۷', '۲۸', '۲۹',
  '۳۰', '۳۱', '۳۲', '۳۳', '۳۴', '۳۵', '۳۶', '۳۷', '۳۸', '۳۹',
  '۴۰', '۴۱', '۴۲', '۴۳', '۴۴', '۴۵', '۴۶', '۴۷', '۴۸', '۴۹',
  '۵۰',
];

function T(en, ur) { return { en, ur }; }
function U(n) { return UR_NUM[n] != undefined ? UR_NUM[n] : String(n); }

function stepTeach(id, en, ur) { return { type: 'teach', id, caption: T(en, ur) }; }
function stepPick(id, en, ur, options, correctIndex, hintEn, hintUr) {
  return {
    type: 'pick',
    id,
    prompt: T(en, ur),
    options: options.map((o, i) => ({ id: `${id}-o${i}`, label: T(o.en, o.ur) })),
    correctIndex,
    hint: T(hintEn, hintUr),
  };
}

// ---------------------------------------------------------------------------
// Content specifications
// A lesson is either a direct spec or a { expand } template expanded over items.
// ---------------------------------------------------------------------------

function direct(en, ur, teachEn, teachUr, askEn, askUr, options, correct, hintEn, hintUr, classes) {
  return {
    en, ur,
    teach: { en: teachEn, ur: teachUr },
    ask: { en: askEn, ur: askUr },
    options,
    correct,
    hint: { en: hintEn, ur: hintUr },
    classes,
  };
}

function tpl(titleEn, titleUr, teachEn, teachUr, askEn, askUr, options, correct, hintEn, hintUr, classes) {
  return { kind: 'tpl', titleEn, titleUr, teachEn, teachUr, askEn, askUr, options, correct, hintEn, hintUr, classes };
}

function option(en, ur) { return { en, ur }; }

const LETTERS = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
const UR_HUROOF = ['الف', 'ب', 'ت', 'ث', 'ج', 'ح', 'خ', 'د', 'ذ', 'ر', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ع', 'غ', 'ف'];
const UR_WORDS = [
  { en: 'Ammi', ur: 'ماں', teachEn: 'Ammi means mother.', teachUr: 'Ammi ka matlab maan hai.', askEn: 'Tap Ammi.', askUr: 'Ammi chhuyein.', hintEn: 'Ammi is your mother.', hintUr: 'Ammi aap ki maan hain.' },
  { en: 'Abba', ur: 'باپ', teachEn: 'Abba means father.', teachUr: 'Abba ka matlab baap hai.', askEn: 'Tap Abba.', askUr: 'Abba chhuyein.', hintEn: 'Abba is your father.', hintUr: 'Abba aap ke baap hain.' },
  { en: 'Bhai', ur: 'بھائی', teachEn: 'Bhai means brother.', teachUr: 'Bhai ka matlab bhai hai.', askEn: 'Tap Bhai.', askUr: 'Bhai chhuyein.', hintEn: 'Bhai is your brother.', hintUr: 'Bhai aap ka bhai hai.' },
  { en: 'Behen', ur: 'بہن', teachEn: 'Behen means sister.', teachUr: 'Behen ka matlab behen hai.', askEn: 'Tap Behen.', askUr: 'Behen chhuyein.', hintEn: 'Behen is your sister.', hintUr: 'Behen aap ki behen hain.' },
  { en: 'Ghar', ur: 'گھر', teachEn: 'Ghar means home.', teachUr: 'Ghar ka matlab ghar hai.', askEn: 'Tap Ghar.', askUr: 'Ghar chhuyein.', hintEn: 'We live in our ghar.', hintUr: 'Hum apne ghar mein rehte hain.' },
  { en: 'Paani', ur: 'پانی', teachEn: 'Paani means water.', teachUr: 'Paani ka matlab paani hai.', askEn: 'Tap Paani.', askUr: 'Paani chhuyein.', hintEn: 'We drink clean paani.', hintUr: 'Hum saaf paani peete hain.' },
  { en: 'Roti', ur: 'روٹی', teachEn: 'Roti means bread.', teachUr: 'Roti ka matlab roti hai.', askEn: 'Tap Roti.', askUr: 'Roti chhuyein.', hintEn: 'Roti is made from atta.', hintUr: 'Roti aate se banti hai.' },
  { en: 'Kitab', ur: 'کتاب', teachEn: 'Kitab means book.', teachUr: 'Kitab ka matlab kitab hai.', askEn: 'Tap Kitab.', askUr: 'Kitab chhuyein.', hintEn: 'We read in kitab.', hintUr: 'Hum kitab parhte hain.' },
  { en: 'School', ur: 'اسکول', teachEn: 'School is where we learn.', teachUr: 'School wahan hai jahan hum seekhte hain.', askEn: 'Tap School.', askUr: 'School chhuyein.', hintEn: 'Teachers teach in school.', hintUr: 'Ustad school mein sikhate hain.' },
  { en: 'Dost', ur: 'دوست', teachEn: 'Dost means friend.', teachUr: 'Dost ka matlab dost hai.', askEn: 'Tap Dost.', askUr: 'Dost chhuyein.', hintEn: 'A dost plays with you.', hintUr: 'Ek dost aap ke saath khelta hai.' },
  { en: 'Maa', ur: 'ماں', teachEn: 'Maa loves you.', teachUr: 'Maa aap se mohabbat karti hai.', askEn: 'Tap Maa.', askUr: 'Maa chhuyein.', hintEn: 'Maa takes care of you.', hintUr: 'Maa aap ki dekh-bhal karti hai.' },
  { en: 'Papa', ur: 'باپ', teachEn: 'Papa works hard.', teachUr: 'Papa mehnat karte hain.', askEn: 'Tap Papa.', askUr: 'Papa chhuyein.', hintEn: 'Papa brings gifts.', hintUr: 'Papa tohfay late hain.' },
];
const WATER_SAVING = [
  { en: 'Turn off tap', ur: 'نل Band karo', teachEn: 'Turn off the tap after use.', teachUr: 'Istemaal ke baad nal band kar dein.', askEn: 'Tap the tap.', askUr: 'Nal chhuyein.', hintEn: 'Save water, save life.', hintUr: 'Paani bachao, jaan bachao.' },
];

const SUBJECTS = [
  // ------------------------------------------------------------------
  // 1. English — letters A–Z, first words, simple sentences
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v1',
    subjectId: 'subject-english-p1',
    subjectEn: 'English',
    subjectUr: 'انگریزی',
    classesBand: ['PLAYGROUP', 'NURSERY'],
    chapters: [
      {
        id: 'chapter-letters-a-z',
        en: 'Letters A to Z',
        ur: 'حروف تہجی: A سے Z تک',
        lessons: LETTERS.map((L, i) => {
          const prev = LETTERS[(i + 25) % 26];
          const next = LETTERS[(i + 1) % 26];
          const opts = [L, next, prev];
          const correct = opts.indexOf(L);
          return tpl(
            (n) => `The letter ${n}`,
            (n) => `حرف ${n}`,
            (n) => `This is capital ${n}.`,
            (n) => `Yeh bada harf ${n} hai.`,
            (n) => `Tap the letter ${n}.`,
            (n) => `Harf ${n} chhuyein.`,
            (n) => [option(n, n), option(next, next), option(prev, prev)],
            () => correct,
            (n) => `${n} is a letter of the alphabet.`,
            (n) => `${n} ek harf hai.`,
            ['PLAYGROUP', 'NURSERY'],
          );
        }).map((t, i) => ({ expand: t, items: [LETTERS[i]] })),
      },
      {
        id: 'chapter-first-words',
        en: 'First Words',
        ur: 'پہلے الفاظ',
        lessons: [
          direct('A for Apple', 'A — سیب', 'A for Apple.', 'A ka matlab apple hai.', 'Tap the word Apple.', 'Alfaz Apple chhuyein.',
            [option('Apple', 'سیب'), option('Ball', 'گند'), option('Cat', 'بلی')], 0,
            'Apple starts with A.', 'Apple ka naam A se shuru hota hai.', ['PLAYGROUP', 'NURSERY']),
          direct('B for Ball', 'B — گیند', 'B for Ball.', 'B ka matlab gend hai.', 'Tap the word Ball.', 'Alfaz Ball chhuyein.',
            [option('Bat', 'بیٹ'), option('Ball', 'گند'), option('Box', 'باکس')], 1,
            'The round toy is a ball.', 'Gol khilona gend hai.', ['PLAYGROUP', 'NURSERY']),
          direct('C for Cat', 'C — بلی', 'C for Cat.', 'C ka matlab billi hai.', 'Tap the word Cat.', 'Alfaz Cat chhuyein.',
            [option('Cat', 'بلی'), option('Cow', 'گائے'), option('Cup', 'کپ')], 0,
            'The cat says meow.', 'Billi miaow marti hai.', ['NURSERY', 'KINDERGARTEN']),
          direct('D for Dog', 'D — کتا', 'D for Dog.', 'D ka matlab kutta hai.', 'Tap the word Dog.', 'Alfaz Dog chhuyein.',
            [option('Dog', 'کتا'), option('Duck', 'بطخ'), option('Deer', 'ہرن')], 0,
            'The dog barks.', 'Kutta bhonkta hai.', ['NURSERY', 'KINDERGARTEN']),
          direct('E for Elephant', 'E — ہاتھی', 'E for Elephant.', 'E ka matlab hathi hai.', 'Tap the word Elephant.', 'Alfaz Elephant chhuyein.',
            [option('Elephant', 'ہاتھی'), option('Egg', 'انڈا'), option('Elk', 'ایلک')], 0,
            'The elephant is big.', 'Hathi bohat bara hai.', ['KINDERGARTEN']),
          direct('F for Fish', 'F — مچھلی', 'F for Fish.', 'F ka matlab machhli hai.', 'Tap the word Fish.', 'Alfaz Fish chhuyein.',
            [option('Fish', 'مچھلی'), option('Frog', 'مینڈک'), option('Fox', 'لومڑی')], 0,
            'Fish swim in water.', 'Machhli paani mein tairti hai.', ['KINDERGARTEN']),
          direct('G for Goat', 'G — بکرہ', 'G for Goat.', 'G ka matlab bakra hai.', 'Tap the word Goat.', 'Alfaz Goat chhuyein.',
            [option('Goat', 'بکرا'), option('Girl', 'لڑکی'), option('Grapes', 'अंगूर')], 0,
            'The goat gives milk.', 'Bakra doodh deta hai.', ['KINDERGARTEN', 'ADVANCED']),
          direct('H for Hen', 'H — مرغی', 'H for Hen.', 'H ka matlab murghi hai.', 'Tap the word Hen.', 'Alfaz Hen chhuyein.',
            [option('Hen', 'مرغی'), option('Horse', 'گھوڑا'), option('Hippo', 'ہپو')], 0,
            'The hen lays eggs.', 'Murghi anday deti hai.', ['ADVANCED']),
          direct('I for Igloo', 'I — آئگلو', 'I for Igloo.', 'I ka matlab igloo hai.', 'Tap the word Igloo.', 'Alfaz Igloo chhuyein.',
            [option('Igloo', 'آئگلو'), option('Ice', 'برف'), option('Iron', 'لوہا')], 0,
            'An igloo is made of ice.', 'Igloo baraf se banta hai.', ['ADVANCED']),
          direct('J for Jug', 'J — जग', 'J for Jug.', 'J ka matlab jag hai.', 'Tap the word Jug.', 'Alfaz Jug chhuyein.',
            [option('Jug', 'jug'), option('Jar', 'ジャー'), option('Juice', 'جوس')], 2,
            'Juice is sweet.', 'Juice meetha hota hai.', ['ADVANCED', 'GRADE1']),
          direct('K for Kite', 'K — پتنگ', 'K for Kite.', 'K ka matlab patang hai.', 'Tap the word Kite.', 'Alfaz Kite chhuyein.',
            [option('Kite', 'پتنگ'), option('King', 'بادشاہ'), option('Key', 'چابی')], 0,
            'We fly a kite in the sky.', 'Hum patang aasmaan mein udate hain.', ['GRADE1']),
          direct('L for Lion', 'L — شیر', 'L for Lion.', 'L ka matlab sher hai.', 'Tap the word Lion.', 'Alfaz Lion chhuyein.',
            [option('Lion', 'شیر'), option('Lamb', 'bhed ka bacha'), option('Lemon', 'لیمو')], 0,
            'The lion is the king of jungle.', 'Sher jungle ka badshah hai.', ['GRADE1']),
        ],
      },
      {
        id: 'chapter-cvc-blending',
        en: 'Blending Fun (CVC)',
        ur: 'Awazain milao',
        lessons: [
          direct('Blend c-a-t', 'Milao c-a-t', 'Blend the sounds: c-a-t says cat!', 'Awazain milao: c-a-t bola cat!',
            'Tap the word cat.', 'Alfaz cat chhuyein.',
            [option('Cat', 'billi'), option('Cap', 'topi'), option('Dog', 'kutta')], 0,
            'C-a-t blends into cat.', 'C-a-t milkar cat banta hai.', ['KINDERGARTEN']),
          direct('Blend d-o-g', 'Milao d-o-g', 'Blend the sounds: d-o-g says dog!', 'Awazain milao: d-o-g bola dog!',
            'Tap the word dog.', 'Alfaz dog chhuyein.',
            [option('Dot', 'nuqta'), option('Dog', 'kutta'), option('Cat', 'billi')], 1,
            'D-o-g blends into dog.', 'D-o-g milkar dog banta hai.', ['KINDERGARTEN']),
          direct('Blend p-i-n', 'Milao p-i-n', 'Blend the sounds: p-i-n says pin!', 'Awazain milao: p-i-n bola pin!',
            'Tap the word pin.', 'Alfaz pin chhuyein.',
            [option('Pan', 'patili'), option('Pen', 'qalam'), option('Pin', 'pin')], 2,
            'P-i-n blends into pin.', 'P-i-n milkar pin banta hai.', ['KINDERGARTEN']),
          direct('Blend b-e-d', 'Milao b-e-d', 'Blend the sounds: b-e-d says bed!', 'Awazain milao: b-e-d bola bed!',
            'Tap the word bed.', 'Alfaz bed chhuyein.',
            [option('Bed', 'bistar'), option('Red', 'laal'), option('Bud', 'kali')], 0,
            'B-e-d blends into bed.', 'B-e-d milkar bed banta hai.', ['KINDERGARTEN']),
          direct('Blend c-u-p', 'Milao c-u-p', 'Blend the sounds: c-u-p says cup!', 'Awazain milao: c-u-p bola cup!',
            'Tap the word cup.', 'Alfaz cup chhuyein.',
            [option('Cap', 'topi'), option('Cup', 'cup'), option('Pup', 'kutte ka bacha')], 1,
            'C-u-p blends into cup.', 'C-u-p milkar cup banta hai.', ['KINDERGARTEN']),
          direct('Blend s-u-n', 'Milao s-u-n', 'Blend the sounds: s-u-n says sun!', 'Awazain milao: s-u-n bola sun!',
            'Tap the word sun.', 'Alfaz sun chhuyein.',
            [option('Fun', 'mazaa'), option('Bun', 'bun'), option('Sun', 'suraj')], 2,
            'S-u-n blends into sun.', 'S-u-n milkar sun banta hai.', ['KINDERGARTEN']),
        ],
      },
      {
        id: 'chapter-digraph-friends',
        en: 'Digraph Friends',
        ur: 'Do hurf ki awaz',
        lessons: [
          direct('sh says shhh', 'sh ki awaz', 's and h join: sh says "shhh". Ship starts with sh.', 's aur h milte hain: sh "shhh" bola. Ship sh se shuru.',
            'Tap the sh word.', 'sh wala alfaz chhuyein.',
            [option('Ship', 'jahaz'), option('Cat', 'billi'), option('Sun', 'suraj')], 0,
            'Shhh — the quiet sound.', 'Shhh — khamosh awaz.', ['GRADE1']),
          direct('ch says ch', 'ch ki awaz', 'c and h join: ch says "ch". Chair starts with ch.', 'c aur h milte hain: ch "ch" bola. Chair ch se shuru.',
            'Tap the ch word.', 'ch wala alfaz chhuyein.',
            [option('Chair', 'kursi'), option('Ship', 'jahaz'), option('Ball', 'gend')], 0,
            'Chair, cheese, chalk — all start with ch.', 'Chair, cheese, chalk — sab ch se shuru.', ['GRADE1']),
          direct('th says th', 'th ki awaz', 't and h join: th says "th". Thumb starts with th.', 't aur h milte hain: th "th" bola. Thumb th se shuru.',
            'Tap the th word.', 'th wala alfaz chhuyein.',
            [option('Thumb', 'angootha'), option('Chair', 'kursi'), option('Ship', 'jahaz')], 0,
            'Thumb, three, think — th words.', 'Thumb, three, think — th alfaz.', ['GRADE1']),
          direct('ng at the end', 'ng aakhir mein', 'n and g join: ng ends words. Ring ends with ng.', 'n aur g milte hain: ng alfaz ke aakhir. Ring ng pe khatam.',
            'Tap the ng word.', 'ng wala alfaz chhuyein.',
            [option('Ring', 'angoothi'), option('Sun', 'suraj'), option('Chair', 'kursi')], 0,
            'Ring, king, song — all end with ng.', 'Ring, king, song — sab ng pe khatam.', ['GRADE1']),
        ],
      },
      {
        id: 'chapter-sight-words',
        en: 'Sight Word Street',
        ur: 'Jaldi parhne ke alfaz',
        lessons: [
          direct('Sight word: the', 'Lafz: the', 'Sight word: the. We see it everywhere!', 'Lafz: the. Yeh har jagah hota hai!',
            "Tap the word 'the'.", "'the' lafz chhuyein.",
            [option('the', 'the'), option('and', 'and'), option('see', 'see')], 0,
            "T-h-e spells 'the'.", 'T-h-e milkar the banta hai.', ['GRADE1']),
          direct("Sight word: and", 'Lafz: and', "Sight word: and joins two things.", 'Lafz: and do cheezain jorta hai.',
            "Tap the word 'and'.", "'and' lafz chhuyein.",
            [option('and', 'and'), option('the', 'the'), option('is', 'is')], 0,
            "A-n-d spells 'and'.", 'A-n-d milkar and banta hai.', ['GRADE1']),
          direct("Sight word: is", 'Lafz: is', "Sight word: is tells what something is.", 'Lafz: is batata hai kya hai.',
            "Tap the word 'is'.", "'is' lafz chhuyein.",
            [option('is', 'is'), option('it', 'it'), option('the', 'the')], 0,
            "I-s spells 'is'.", 'I-s milkar is banta hai.', ['GRADE1']),
          direct("Sight word: it", 'Lafz: it', "Sight word: it points to a thing.", 'Lafz: it kisi cheez ki taraf ishara.',
            "Tap the word 'it'.", "'it' lafz chhuyein.",
            [option('it', 'it'), option('is', 'is'), option('in', 'in')], 0,
            "I-t spells 'it'.", 'I-t milkar it banta hai.', ['GRADE1']),
          direct("Sight word: I", 'Lafz: I', "Sight word: I means yourself!", 'Lafz: I ka matlab aap khud!',
            "Tap the word 'I'.", "'I' lafz chhuyein.",
            [option('I', 'I'), option('a', 'a'), option('the', 'the')], 0,
            "'I' is always written big.", "'I' hamesha bade hurf se.", ['GRADE1']),
          direct("Sight word: see", 'Lafz: see', "Sight word: see — with your eyes!", 'Lafz: see — aankhon se!',
            "Tap the word 'see'.", "'see' lafz chhuyein.",
            [option('see', 'see'), option('the', 'the'), option('and', 'and')], 0,
            "S-e-e spells 'see'.", 'S-e-e milkar see banta hai.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 2. Urdu Qaida — huroof + first words
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v2',
    subjectId: 'subject-urdu-p2',
    subjectEn: 'Urdu Qaida',
    subjectUr: 'قاعدہ',
    classesBand: ['PLAYGROUP', 'NURSERY'],
    chapters: [
      {
        id: 'chapter-huroof',
        en: 'Huroof-e-Tahaji',
        ur: 'حروف تہجی',
        lessons: UR_HUROOF.map((h, i) => {
          const opts = [UR_HUROOF[i], UR_HUROOF[(i + 1) % UR_HUROOF.length], UR_HUROOF[(i + 2) % UR_HUROOF.length]];
          return tpl(
            (n) => `The letter ${n}`,
            (n) => `حرف ${n}`,
            (n) => `This is the Urdu letter ${n}.`,
            (n) => `Yeh Urdu ka harf ${n} hai.`,
            (n) => `Tap the letter ${n}.`,
            (n) => `Harf ${n} chhuyein.`,
            () => opts.map((h) => option(h, h)),
            () => 0,
            (n) => `${n} is an Urdu letter.`,
            (n) => `${n} ek Urdu harf hai.`,
            ['PLAYGROUP', 'NURSERY'],
          );
        }).map((t, i) => ({ expand: t, items: [UR_HUROOF[i]] })),
      },
      {
        id: 'chapter-first-words',
        en: 'First Urdu Words',
        ur: 'پہلے اردو الفاظ',
        lessons: UR_WORDS.slice(0, 12).map((w, i) => direct(w.en, w.ur, w.teachEn, w.teachUr, w.askEn, w.askUr,
          [option(w.ur, w.ur), option(UR_WORDS[(i + 1) % UR_WORDS.length].ur, UR_WORDS[(i + 1) % UR_WORDS.length].ur),
           option(UR_WORDS[(i + 2) % UR_WORDS.length].ur, UR_WORDS[(i + 2) % UR_WORDS.length].ur)],
          0, w.hintEn, w.hintUr, ['PLAYGROUP', 'NURSERY'])),
      },
      {
        id: 'chapter-harakaat',
        en: 'Harakaat Sounds',
        ur: 'زبر زیر پیش',
        lessons: [
          direct('Zabar gives "a"', 'زبر "a" awaz', 'Zabar sits above a letter and gives the "a" sound.', 'Zabar harf ke upar hota hai aur "a" awaz deta hai.',
            'Tap the zabar sign.', 'Zabar ka nishan chhuyein.',
            [option('Zabar (a)', 'زَبر'), option('Zer (i)', 'زیر'), option('Pesh (u)', 'پیش')], 0,
            'Zabar: the line above.', 'Zabar: upar wali lakeer.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Zer gives "i"', 'زیر "i" awaz', 'Zer sits below a letter and gives the "i" sound.', 'Zer harf ke neechay hota hai aur "i" awaz deta hai.',
            'Tap the zer sign.', 'Zer ka nishan chhuyein.',
            [option('Zer (i)', 'زیر'), option('Zabar (a)', 'زَبر'), option('Pesh (u)', 'پیش')], 0,
            'Zer: the line below.', 'Zer: neechay wali lakeer.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Pesh gives "u"', 'پیش "u" awaz', 'Pesh sits above a letter and gives the "u" sound.', 'Pesh harf ke upar hota hai aur "u" awaz deta hai.',
            'Tap the pesh sign.', 'Pesh ka nishan chhuyein.',
            [option('Pesh (u)', 'پیش'), option('Zabar (a)', 'زَبر'), option('Zer (i)', 'زیر')], 0,
            'Pesh looks like a tiny damroo.', 'Pesh chota damroo jaisa lagta hai.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Ba + zabar = ba', 'ب + زبر = بَ', 'Ba with zabar sounds "ba".', 'Bay ke saath zabar "ba" bola.',
            'Tap ba.', 'Ba chhuyein.',
            [option('ba (بَ)', 'بَ'), option('bi (بِ)', 'بِ'), option('bu (بُ)', 'بُ')], 0,
            'Zabar on Ba makes ba.', 'Bay par zabar ba banata hai.', ['ADVANCED', 'GRADE1']),
          direct('Ta + zabar = ta', 'ت + زبر = تَ', 'Ta with zabar sounds "ta".', 'Tay ke saath zabar "ta" bola.',
            'Tap ta.', 'Ta chhuyein.',
            [option('ta (تَ)', 'تَ'), option('ti (تِ)', 'تِ'), option('tu (تُ)', 'تُ')], 0,
            'Zabar on Ta makes ta.', 'Tay par zabar ta banata hai.', ['ADVANCED', 'GRADE1']),
          direct('Jeem + zabar = ja', 'ج + زبر = جَ', 'Jeem with zabar sounds "ja".', 'Jeem ke saath zabar "ja" bola.',
            'Tap ja.', 'Ja chhuyein.',
            [option('ja (جَ)', 'جَ'), option('ji (جِ)', 'جِ'), option('ju (جُ)', 'جُ')], 0,
            'Zabar on Jeem makes ja.', 'Jeem par zabar ja banata hai.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 3. Mathematics — counting 1–50, shapes
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v3',
    subjectId: 'subject-maths-p3',
    subjectEn: 'Mathematics',
    subjectUr: 'حساب',
    classesBand: ['NURSERY', 'KINDERGARTEN'],
    chapters: [
      {
        id: 'chapter-counting-1-50',
        en: 'Counting 1 to 50',
        ur: 'گنتی ۱ سے ۵۰ تک',
        lessons: Array.from({ length: 50 }, (_, i) => {
          const n = i + 1;
          const prev = n > 1 ? String(n - 1) : String(n + 1);
          const nx = n < 50 ? String(n + 1) : String(n - 1);
          const opts = [String(n), prev, nx];
          const correct = opts.indexOf(String(n));
          return tpl(
            (m) => `Count to ${m}`,
            (m) => `${U(m)} گنیں`,
            (m) => `The number ${m}.`,
            (m) => `Yeh adad ${m} hai.`,
            (m) => `Tap the number ${m}.`,
            (m) => `Adad ${m} chhuyein.`,
            (m) => [option(String(m), U(m)), option(prev, U(parseInt(prev))), option(nx, U(parseInt(nx)))],
            () => correct,
            (m) => `Count ${m} dots: ` + '● '.repeat(m > 10 ? 10 : m),
            (m) => `${U(m)} ginne: ` + '● '.repeat(m > 10 ? 10 : m),
            ['NURSERY', 'KINDERGARTEN'],
          );
        }).map((t, i) => ({ expand: t, items: [i + 1] })),
      },
      {
        id: 'chapter-shapes',
        en: 'Shapes and Sizes',
        ur: 'شکلوں اور سائز',
        lessons: [
          direct('Circle', 'دائرہ', 'A circle is round.', 'Daira gol hota hai.', 'Tap the circle.', 'Daira chhuyein.',
            [option('Circle', 'دائرہ'), option('Square', 'مربع'), option('Triangle', 'مثلث')], 0,
            'The round shape is a circle.', 'Gol shakl daira hai.', ['NURSERY', 'KINDERGARTEN']),
          direct('Square', 'مربع', 'A square has four equal sides.', 'Murabbe ke chabar barabar kinare hote hain.', 'Tap the square.', 'Murabba chhuyein.',
            [option('Square', 'مربع'), option('Circle', 'دائرہ'), option('Triangle', 'مثلث')], 0,
            'Four equal sides make a square.', 'Chabar barabar kinare murabba banate hain.', ['KINDERGARTEN']),
          direct('Triangle', 'مثلث', 'A triangle has three sides.', 'Musalas ke teen kinare hote hain.', 'Tap the triangle.', 'Musalas chhuyein.',
            [option('Triangle', 'مثلث'), option('Square', 'مربع'), option('Circle', 'دائرہ')], 0,
            'Three sides make a triangle.', 'Teen kinare musalas banate hain.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Rectangle', 'مستطیل', 'A rectangle has four sides.', 'Imtiazi shakl ke char kinare hote hain.', 'Tap the rectangle.', 'Rectangle chhuyein.',
            [option('Rectangle', 'rectangle'), option('Circle', 'دائرہ'), option('Triangle', 'مثلث')], 0,
            'Opposite sides are equal.', 'Mukhalif kinare barabar hain.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Star', 'ستارہ', 'A star shines in the night.', 'Sitara raat ko chamakta hai.', 'Tap the star.', 'Sitara chhuyein.',
            [option('Star', 'ستارہ'), option('Moon', 'چاند'), option('Sun', 'سورج')], 0,
            'The star twinkles.', 'Sitara chamakta hai.', ['NURSERY', 'KINDERGARTEN']),
          direct('Heart', 'دل', 'A heart means love.', 'Dil ka matlab mohabbat hai.', 'Tap the heart.', 'Dil chhuyein.',
            [option('Heart', 'دل'), option('Star', 'ستارہ'), option('Circle', 'دائرہ')], 0,
            'We love our family.', 'Hum apne khandan se mohabbat karte hain.', ['PLAYGROUP', 'NURSERY']),
        ],
      },
      {
        id: 'chapter-number-bonds',
        en: 'Number Bonds to 5',
        ur: '۵ کے jode',
        lessons: [
          direct('1 and 4 make 5', '۱ اور ۴ = ۵', '1 and 4 together make 5!', '۱ اور ۴ مل کر ۵ بنے!',
            'Tap what makes 5 with 1.', '۱ کے saath ۵ kaun banata hai?',
            [option('4', U(4)), option('2', U(2)), option('3', U(3))], 0,
            '1 + 4 = 5.', '۱ + ۴ = ۵.', ['KINDERGARTEN']),
          direct('2 and 3 make 5', '۲ اور ۳ = ۵', '2 and 3 together make 5!', '۲ اور ۳ مل کر ۵ بنے!',
            'Tap what makes 5 with 2.', '۲ کے saath ۵ kaun banata hai?',
            [option('3', U(3)), option('4', U(4)), option('1', U(1))], 0,
            '2 + 3 = 5.', '۲ + ۳ = ۵.', ['KINDERGARTEN']),
          direct('0 and 5 make 5', '۰ اور ۵ = ۵', '0 and 5 together make 5!', '۰ اور ۵ مل کر ۵ بنے!',
            'Tap what makes 5 with 0.', '۰ کے saath ۵ kaun banata hai?',
            [option('5', U(5)), option('1', U(1)), option('4', U(4))], 0,
            'Nothing added to 5 stays 5.', 'Kuch nahi mila to 5 hi raha.', ['KINDERGARTEN']),
          direct('Apple story: 2 + 3', 'Seb ki kahani: ۲ + ۳', '2 apples + 3 apples = 5 apples.', '۲ seb + ۳ seb = ۵ seb.',
            'Tap the total apples.', 'Kul seb kitne?',
            [option('5', U(5)), option('4', U(4)), option('6', U(6))], 0,
            'Count them all: 5!', 'Sab gin lo: ۵!', ['KINDERGARTEN']),
          direct('Which pair makes 5?', 'Kaun sa joda ۵ banaye?', 'Find the pair that makes 5.', 'Wo joda dhoondo jo ۵ banaye.',
            'Tap the pair that makes 5.', '۵ banane wala joda chhuyein.',
            [option('2 and 3', '۲ اور ۳'), option('1 and 3', '۱ اور ۳'), option('2 and 2', '۲ اور ۲')], 0,
            '2 + 3 = 5 — well done!', '۲ + ۳ = ۵ — shabash!', ['KINDERGARTEN']),
        ],
      },
      {
        id: 'chapter-place-value',
        en: 'Tens and Ones',
        ur: 'Dhai aur ikai',
        lessons: [
          direct('10 ones make 1 ten', '۱۰ ikai = ۱ dhai', '10 ones group together to make 1 ten!', '۱۰ ikai milkar ۱ dhai banti hain!',
            'Tap 1 ten.', '۱ dhai chhuyein.',
            [option('10', U(10)), option('1', U(1)), option('100', U(100))], 0,
            'A ten is ten ones hugged together.', 'Dahi das ikai ka jhund hai.', ['GRADE1']),
          direct('Ones in 14', '۱۴ mein ikai', 'In 14, the digit 4 means 4 ones.', '۱۴ mein angka ۴ ka matlab ۴ ikai.',
            'Tap the ones digit of 14.', '۱۴ ki ikai chhuyein.',
            [option('4', U(4)), option('1', U(1)), option('14', U(14))], 0,
            'The last digit counts ones.', 'Aakhri angka ikai ginta hai.', ['GRADE1']),
          direct('Build 23', '۲۳ banao', '2 tens + 3 ones = 23.', '۲ dhai + ۳ ikai = ۲۳.',
            'Tap 2 tens and 3 ones.', '۲ dhai aur ۳ ikai wala angka chhuyein.',
            [option('23', U(23)), option('32', U(32)), option('25', U(25))], 0,
            'Tens first, ones second: 23.', 'Pehle dhai, phir ikai: ۲۳.', ['GRADE1']),
          direct('Compare 45 and 54', '۴۵ aur ۵۴', '45 and 54: compare the tens first. 54 is bigger!', '۴۵ aur ۵۴: pehle dhai dekho. ۵۴ bara hai!',
            'Tap the bigger number.', 'Bara angka chhuyein.',
            [option('54', U(54)), option('45', U(45)), option('40', U(40))], 0,
            '5 tens beat 4 tens.', '۵ dhai, ۴ dhai se bare.', ['GRADE1']),
          direct('Make ten: 9 + 1', 'Das banao: ۹ + ۱', '9 needs 1 more to make 10. Make ten first!', '۹ ko ۱ aur chahiye das ke liye. Pehle das banao!',
            'Tap what makes 10 with 9.', '۹ کے saath ۱۰ kaun banata hai?',
            [option('1', U(1)), option('2', U(2)), option('9', U(9))], 0,
            '9 + 1 = 10. Making ten helps big sums!', '۹ + ۱ = ۱۰. Das banana bare sawal asaan karta hai!', ['GRADE1']),
        ],
      },
      {
        id: 'chapter-add-subtract',
        en: 'Add & Subtract within 20',
        ur: '۲۰ tak jama aur tafreeq',
        lessons: [
          direct('Count on: 8 + 2', 'Ginti jari rakho: ۸ + ۲', '8 + 2: put 8 in your head, count on: 9, 10!', '۸ + ۲: 8 yaad rakho, ginti: ۹, ۱۰!',
            'Tap 8 + 2.', '۸ + ۲ chhuyein.',
            [option('10', U(10)), option('9', U(9)), option('12', U(12))], 0,
            'Count on from the bigger number.', 'Bare angka se ginti jari rakho.', ['GRADE1']),
          direct('Doubles: 6 + 6', 'Dugna: ۶ + ۶', '6 + 6 = 12. Doubles are easy to remember!', '۶ + ۶ = ۱۲. Dugne yaad rakhna asaan!',
            'Tap 6 + 6.', '۶ + ۶ chhuyein.',
            [option('12', U(12)), option('10', U(10)), option('14', U(14))], 0,
            '6 and 6 — double six!', '۶ aur ۶ — dugna chhe!', ['GRADE1']),
          direct('Think addition: 12 - 3', 'Jama se socho: ۱۲ - ۳', '12 - 3: think 3 + ? = 12. It is 9!', '۱۲ - ۳: socho ۳ + ? = ۱۲. Jawab ۹!',
            'Tap 12 - 3.', '۱۲ - ۳ chhuyein.',
            [option('9', U(9)), option('8', U(8)), option('10', U(10))], 0,
            'Subtraction and addition are partners.', 'Tafreeq aur jama dost hain.', ['GRADE1']),
          direct('Ball story', 'Gend ki kahani', 'You have 5 balls and get 3 more. 5 + 3 = 8!', 'Tumhare paas ۵ gend, ۳ aur milein. ۵ + ۳ = ۸!',
            'Tap how many balls now.', 'Ab kitni gend hain?',
            [option('8', U(8)), option('7', U(7)), option('6', U(6))], 0,
            '5 + 3 = 8 balls.', '۵ + ۳ = ۸ gend.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 4. Science — senses, plants, weather
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v4',
    subjectId: 'subject-science-p4',
    subjectEn: 'Science',
    subjectUr: 'سائنس',
    classesBand: ['KINDERGARTEN', 'ADVANCED'],
    chapters: [
      {
        id: 'chapter-senses',
        en: 'My Five Senses',
        ur: 'میری پانچ حسیں',
        lessons: [
          direct('Seeing', 'دیکھنا', 'We see with our eyes.', 'Hum aankhon se dekhte hain.', 'Tap the eye.', 'Aankh chhuyein.',
            [option('Eye', 'آنکھ'), option('Ear', 'کان'), option('Nose', 'ناک')], 0,
            'Eyes help us see.', 'Aankhein humein dekhne mein madad karti hain.', ['KINDERGARTEN']),
          direct('Hearing', 'سننا', 'We hear with our ears.', 'Hum kaanon se sunte hain.', 'Tap the ear.', 'Kaan chhuyein.',
            [option('Nose', 'ناک'), option('Ear', 'کان'), option('Mouth', 'مون')], 1,
            'Ears help us hear sounds.', 'Kaan awaaz sunne mein madad karte hain.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Smelling', 'سونگھنا', 'We smell with our nose.', 'Hum naak se soonghte hain.', 'Tap the nose.', 'Naak chhuyein.',
            [option('Nose', 'ناک'), option('Eye', 'آنکھ'), option('Tongue', 'زبان')], 0,
            'The nose smells flowers.', 'Naak phoolon ki khushboo soonghti hai.', ['ADVANCED']),
          direct('Tasting', 'چکھنا', 'We taste with our tongue.', 'Hum zubaan se chakhte hain.', 'Tap the tongue.', 'Zubaan chhuyein.',
            [option('Tongue', 'زبان'), option('Nose', 'ناک'), option('Eye', 'آنکھ')], 0,
            'The tongue tastes food.', 'Zubaan khane ka swad leti hai.', ['ADVANCED']),
          direct('Touching', 'چھونا', 'We touch with our skin.', 'Hum jald se chhote hain.', 'Tap the hand.', 'Haath chhuyein.',
            [option('Hand', 'ہاتھ'), option('Foot', 'پاؤں'), option('Eye', 'آنکھ')], 0,
            'Hands touch things.', 'Haath cheezon ko chhoo-te hain.', ['ADVANCED', 'GRADE1']),
        ],
      },
      {
        id: 'chapter-plants-weather',
        en: 'Plants and Weather',
        ur: 'پودے اور موسم',
        lessons: [
          direct('Plants need water', 'پودوں کو پانی کی ضرورت', 'Water helps plants grow.', 'Paani paudon ko barhne mein madad deta hai.', 'Tap the plant.', 'Pauda chhuyein.',
            [option('Plant', 'پودا'), option('Stone', 'پتھر'), option('Ball', 'گند')], 0,
            'Green leaves belong to a plant.', 'Sabz patte paude ke hote hain.', ['KINDERGARTEN']),
          direct('Rain', 'بارش', 'Rain falls from clouds.', 'Barish badalon se girti hai.', 'Tap the cloud.', 'Badal chhuyein.',
            [option('Cloud', 'بادل'), option('Sun', 'سورج'), option('Star', 'ستارہ')], 0,
            'Clouds bring rain.', 'Badal barish late hain.', ['ADVANCED']),
          direct('Sunshine', 'دھوپ', 'The sun gives light and heat.', 'Suraj roshni aur garmi deta hai.', 'Tap the sun.', 'Suraj chhuyein.',
            [option('Sun', 'سورج'), option('Moon', 'چاند'), option('Cloud', 'بادل')], 0,
            'The sun rises in the morning.', 'Suraj subah nikalta hai.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 5. General Knowledge — Pakistan, seasons
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v5',
    subjectId: 'subject-gk-p5',
    subjectEn: 'General Knowledge',
    subjectUr: 'عمومی معلومات',
    classesBand: ['KINDERGARTEN', 'ADVANCED', 'GRADE1'],
    chapters: [
      {
        id: 'chapter-pakistan',
        en: 'My Country Pakistan',
        ur: 'میرا ملک پاکستان',
        lessons: [
          direct('Pakistan', 'پاکستان', 'Pakistan is our country.', 'Pakistan hamara mulk hai.', 'Tap Pakistan.', 'Pakistan par tap karein.',
            [option('Pakistan', 'پاکستان'), option('India', 'بھارت'), option('Iran', 'ایران')], 0,
            'We live in Pakistan.', 'Hum Pakistan mein rehte hain.', ['KINDERGARTEN', 'GRADE1']),
          direct('Flag', 'جھنڈا', 'Our flag is green and white.', 'Hamara jhanda sabz aur safed hai.', 'Tap the flag.', 'Jhanda chhuyein.',
            [option('Flag', 'جھنڈا'), option('Ball', 'گند'), option('Kite', 'پتنگ')], 0,
            'The flag waves in the wind.', 'Jhanda hawa mein lahraata hai.', ['GRADE1']),
          direct('Capital city', 'دارالحکومت', 'Islamabad is the capital.', 'Islamabad dar-ul-hukumat hai.', 'Tap Islamabad.', 'Islamabad chhuyein.',
            [option('Islamabad', 'اسلام آباد'), option('Karachi', 'کراچی'), option('Lahore', 'لاہور')], 0,
            'The President lives in Islamabad.', 'Sadar Islamabad mein rehte hain.', ['GRADE1']),
          direct('National language', 'قومی زبان', 'Urdu is our national language.', 'Urdu hamari qaumi zaban hai.', 'Tap Urdu.', 'Urdu chhuyein.',
            [option('Urdu', 'اردو'), option('English', 'انگریزی'), option('Arabic', 'عربی')], 0,
            'We speak Urdu at home.', 'Hum ghar mein Urdu bolte hain.', ['GRADE1']),
        ],
      },
      {
        id: 'chapter-seasons',
        en: 'Seasons and Weather',
        ur: 'موسم اور موسمات',
        lessons: [
          direct('Summer', 'گرمیاں', 'Summer is hot.', 'Garmiyan garam hoti hain.', 'Tap the sun.', 'Suraj chhuyein.',
            [option('Sun', 'سورج'), option('Cloud', 'بادل'), option('Snow', 'برف')], 0,
            'The sun shines in summer.', 'Garmiyon mein suraj chamakta hai.', ['ADVANCED']),
          direct('Winter', 'سرمیاں', 'Winter is cold.', 'Sardiyan sard hoti hain.', 'Tap the snow.', 'Baraf chhuyein.',
            [option('Snow', 'برف'), option('Sun', 'سورج'), option('Rain', 'بارش')], 0,
            'Snow falls in winter.', 'Sardiyon mein baraf girti hai.', ['ADVANCED', 'GRADE1']),
          direct('Rainy season', 'بارش کا موسم', 'Rain falls in the monsoon.', 'Barish monsoon mein girti hai.', 'Tap the umbrella.', 'Chhatri chhuyein.',
            [option('Umbrella', 'چھتری'), option('Hat', 'ٹوپی'), option('Bag', 'بیگ')], 0,
            'An umbrella keeps you dry.', 'Chhatri aap ko khushk rakhti hai.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 6. Islamiyat
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v6',
    subjectId: 'subject-islamiyat-p6',
    subjectEn: 'Islamiyat',
    subjectUr: 'اسلامیات',
    classesBand: ['KINDERGARTEN', 'ADVANCED', 'GRADE1'],
    chapters: [
      {
        id: 'chapter-basics',
        en: 'Islamic Basics',
        ur: 'اسلامی بنیادی باتیں',
        lessons: [
          direct('Kalima Tayyaba', 'کلمہ طیّبة', 'La ilaha illallah.', 'La ilaha illallah.', 'Tap Kalima Tayyaba.', 'Kalima Tayyaba chhuyein.',
            [option('Kalima Tayyaba', 'کلمہ طیّبة'), option('Kalima Shahadat', 'کلمہ شهادت'), option('Kalima Tamjeed', 'کلمہ تمجید')], 0,
            'Kalima Tayyaba is the first Kalima.', 'Kalima Tayyaba pehla kalima hai.', ['ADVANCED', 'GRADE1']),
          direct('Bismillah', 'بسم اللہ', 'Say Bismillah before eating.', 'Khane se pehle Bismillah kehiyein.', 'Tap Bismillah.', 'Bismillah chhuyein.',
            [option('Bismillah', 'بسم اللہ'), option('Alhamdulillah', 'الhamdulillah'), option('SubhanAllah', 'سبحان اللہ')], 0,
            'We say Bismillah before eating food.', 'Hum khana khane se pehle Bismillah kehte hain.', ['GRADE1']),
          direct('Salam', 'السلام علیکم', 'Say Assalam-o-Alaikum.', 'Assalam-o-Alaikum kehiyein.', 'Tap Salam.', 'Salam chhuyein.',
            [option('Assalam-o-Alaikum', 'السلام علیکم'), option('Hello', 'ہیلو'), option('Bye', 'الविदा')], 0,
            'Muslims greet with Salam.', 'Musalman Salam se milte hain.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Alhamdulillah', 'الحمدللہ', 'Say Alhamdulillah after eating.', 'Khane ke baad Alhamdulillah kehiyein.', 'Tap Alhamdulillah.', 'Alhamdulillah chhuyein.',
            [option('Alhamdulillah', 'الحمدللہ'), option('Bismillah', 'بسم اللہ'), option('MashaAllah', 'ماشاءاللہ')], 0,
            'Alhamdulillah means all praise is for Allah.', 'Alhamdulillah ka matlab tamam tareef Allah ke liye hai.', ['ADVANCED', 'GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 7. Qaida — Noorani Qaida basics
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v7',
    subjectId: 'subject-qada-p7',
    subjectEn: 'Qaida',
    subjectUr: 'نورانی قاعدہ',
    classesBand: ['NURSERY', 'KINDERGARTEN', 'ADVANCED'],
    chapters: [
      {
        id: 'chapter-noorani-1',
        en: 'Noorani Qaida: Lesson 1',
        ur: 'نورانی قاعدہ: سبق ۱',
        lessons: [
          direct('Alif with fatha', 'الف مع فتحہ', 'Alif with fatha sounds like "aa".', 'Alif fatha "آ" bola jata hai.', 'Tap Alif.', 'Alif chhuyein.',
            [option('Alif', 'الف'), option('Ba', 'بے'), option('Ta', 'تاء')], 0,
            'Alif is the first letter.', 'Alif pehla harf hai.', ['NURSERY', 'KINDERGARTEN']),
          direct('Ba with fatha', 'بے مع فتحہ', 'Ba with fatha sounds like "ba".', 'Ba fatha "بَ" bola jata hai.', 'Tap Ba.', 'Ba chhuyein.',
            [option('Ba', 'بے'), option('Ta', 'تاء'), option('Alif', 'الف')], 0,
            'Ba has one dot below.', 'Ba ke neechay ek nuqta hai.', ['KINDERGARTEN']),
          direct('Ta with fatha', 'تاء مع فتحہ', 'Ta with fatha sounds like "ta".', 'Ta fatha "تَ" bola jata hai.', 'Tap Ta.', 'Ta chhuyein.',
            [option('Ta', 'تاء'), option('Ba', 'بے'), option('Sa', 'ث')], 0,
            'Ta has two dots above.', 'Ta ke upar do nuqte hain.', ['ADVANCED']),
          direct('Jeem with fatha', 'جیم مع فتحہ', 'Jeem with fatha sounds like "jeem".', 'Jeem fatha "جِم" bola jata hai.', 'Tap Jeem.', 'Jeem chhuyein.',
            [option('Jeem', 'جیم'), option('Ta', 'تاء'), option('Da', 'دال')], 0,
            'Jeem curves like a hook.', 'Jeem kucha kaisa hai.', ['ADVANCED']),
        ],
      },
      {
        id: 'chapter-harakaat-fluency',
        en: 'Harakaat Fluency',
        ur: 'اعراب ki raftaar',
        lessons: [
          direct('Ba with kasra', 'بے مع کسرہ', 'Ba with kasra sounds "bi".', 'Bay ke saath zer "bi" bola.',
            'Tap bi.', 'Bi chhuyein.',
            [option('bi (بِ)', 'بِ'), option('ba (بَ)', 'بَ'), option('bu (بُ)', 'بُ')], 0,
            'Kasra sits below and says "i".', 'Zer neechay hota hai aur "i" bolta hai.', ['GRADE1']),
          direct('Ba with damma', 'بے مع ضمہ', 'Ba with damma sounds "bu".', 'Bay ke saath pesh "bu" bola.',
            'Tap bu.', 'Bu chhuyein.',
            [option('bu (بُ)', 'بُ'), option('ba (بَ)', 'بَ'), option('bi (بِ)', 'بِ')], 0,
            'Damma sits above and says "u".', 'Pesh upar hota hai aur "u" bolta hai.', ['GRADE1']),
          direct('Ta with kasra', 'تاء مع کسرہ', 'Ta with kasra sounds "ti".', 'Tay ke saath zer "ti" bola.',
            'Tap ti.', 'Ti chhuyein.',
            [option('ti (تِ)', 'تِ'), option('ta (تَ)', 'تَ'), option('tu (تُ)', 'تُ')], 0,
            'Zer changes the sound to "i".', 'Zer awaz ko "i" bana deta hai.', ['GRADE1']),
          direct('Jeem with damma', 'جیم مع ضمہ', 'Jeem with damma sounds "ju".', 'Jeem ke saath pesh "ju" bola.',
            'Tap ju.', 'Ju chhuyein.',
            [option('ju (جُ)', 'جُ'), option('ja (جَ)', 'جَ'), option('ji (جِ)', 'جِ')], 0,
            'Pesh changes the sound to "u".', 'Pesh awaz ko "u" bana deta hai.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 8. Art — colours
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v8',
    subjectId: 'subject-art-p8',
    subjectEn: 'Art',
    subjectUr: 'فن',
    classesBand: ['PLAYGROUP', 'NURSERY', 'KINDERGARTEN'],
    chapters: [
      {
        id: 'chapter-colours',
        en: 'Colours',
        ur: 'رنگ',
        lessons: [
          direct('Red', 'سرخ', 'This is red.', 'Yeh surkh rang hai.', 'Tap the red one.', 'Surkh wala chhuyein.',
            [option('Red', 'سرخ'), option('Blue', 'نیلا'), option('Green', 'سبز')], 0,
            'Apples are red.', 'Seb surkh hote hain.', ['PLAYGROUP', 'NURSERY']),
          direct('Blue', 'نیلا', 'This is blue.', 'Yeh neela rang hai.', 'Tap the blue one.', 'Neela wala chhuyein.',
            [option('Blue', 'نیلا'), option('Red', 'سرخ'), option('Yellow', 'پیلا')], 0,
            'The sky is blue.', 'Aasmaan neela hota hai.', ['NURSERY', 'KINDERGARTEN']),
          direct('Green', 'سبز', 'This is green.', 'Yeh sabz rang hai.', 'Tap the green one.', 'Sabz wala chhuyein.',
            [option('Green', 'سبز'), option('Red', 'سرخ'), option('Blue', 'نیلا')], 0,
            'Leaves are green.', 'Pattay sabz hote hain.', ['KINDERGARTEN']),
          direct('Yellow', 'پیلا', 'This is yellow.', 'Yeh peela rang hai.', 'Tap the yellow one.', 'Peela wala chhuyein.',
            [option('Yellow', 'پیلا'), option('Green', 'سبز'), option('Red', 'سرخ')], 0,
            'The sun is yellow.', 'Suraj peela hota hai.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Orange', 'narangi... no نارنگی', 'This is orange.', 'Yeh narangi rang hai.', 'Tap the orange one.', 'Narangi wala chhuyein.',
            [option('Orange', 'narangi'), option('Red', 'سرخ'), option('Yellow', 'پیلا')], 0,
            'Oranges are orange.', 'Malta narangi hota hai.', ['KINDERGARTEN']),
          direct('Purple', 'جامنی', 'This is purple.', 'Yeh jamni rang hai.', 'Tap the purple one.', 'Jamni wala chhuyein.',
            [option('Purple', 'جامنی'), option('Red', 'سرخ'), option('Blue', 'نیلا')], 0,
            'Brinjal is purple.', 'Baingan jamni hota hai.', ['PLAYGROUP', 'KINDERGARTEN']),
          direct('Black', 'سیاہ', 'This is black.', 'Yeh siyah rang hai.', 'Tap the black one.', 'Siyah wala chhuyein.',
            [option('Black', 'سیاہ'), option('White', 'سفید'), option('Red', 'سرخ')], 0,
            'The board is black.', 'Board siyah hota hai.', ['PLAYGROUP', 'NURSERY']),
          direct('White', 'سفید', 'This is white.', 'Yeh safed rang hai.', 'Tap the white one.', 'Safed wala chhuyein.',
            [option('White', 'سفید'), option('Black', 'سیاہ'), option('Blue', 'نیلا')], 0,
            'Milk is white.', 'Doodh safed hota hai.', ['NURSERY', 'KINDERGARTEN']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 9. Computer — parts
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v9',
    subjectId: 'subject-computer-p9',
    subjectEn: 'Computer',
    subjectUr: 'کمپیوٹر',
    classesBand: ['ADVANCED', 'GRADE1'],
    chapters: [
      {
        id: 'chapter-parts',
        en: 'Parts of a Computer',
        ur: 'کمپیوٹر کے حصے',
        lessons: [
          direct('Monitor', 'مانیٹر', 'The monitor shows pictures.', 'Monitor tasaveer dikhata hai.', 'Tap the monitor.', 'Monitor par tap karein.',
            [option('Monitor', 'مانیٹر'), option('Keyboard', 'کی بورڈ'), option('Mouse', 'ماؤس')], 0,
            'You watch the monitor.', 'Aap monitor dekhte hain.', ['ADVANCED']),
          direct('Keyboard', 'کی بورڈ', 'We type on the keyboard.', 'Hum keyboard par type karte hain.', 'Tap the keyboard.', 'Keyboard par tap karein.',
            [option('Keyboard', 'کی بورڈ'), option('Monitor', 'مانیٹر'), option('Mouse', 'ماؤس')], 0,
            'The keyboard has keys.', 'Keyboard par keys hoti hain.', ['GRADE1']),
          direct('Mouse', 'ماؤس', 'The mouse moves the pointer.', 'Mouse pointer move karta hai.', 'Tap the mouse.', 'Mouse par tap karein.',
            [option('Mouse', 'ماؤس'), option('Monitor', 'مانیٹر'), option('Keyboard', 'کی بورڈ')], 0,
            'Click with the mouse.', 'Mouse se click karein.', ['GRADE1']),
          direct('CPU', 'سی پی یو', 'The CPU is the brain of the computer.', 'CPU computer ka dimagh hai.', 'Tap the CPU.', 'CPU par tap karein.',
            [option('CPU', 'سی پی یو'), option('Monitor', 'مانیٹر'), option('Keyboard', 'کی بورڈ')], 0,
            'The CPU processes data.', 'CPU data process karta hai.', ['ADVANCED', 'GRADE1']),
          direct('Printer', 'پرنٹر', 'The printer prints paper.', 'Printer kagaz print karta hai.', 'Tap the printer.', 'Printer par tap karein.',
            [option('Printer', 'پرنٹر'), option('Monitor', 'مانیٹر'), option('Mouse', 'ماؤس')], 0,
            'We print pages on the printer.', 'Hum printer par safhay print karte hain.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 10. EVS — cleanliness
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v10',
    subjectId: 'subject-evs-p10',
    subjectEn: 'Environmental Studies',
    subjectUr: 'ماحولیات',
    classesBand: ['ADVANCED', 'GRADE1'],
    chapters: [
      {
        id: 'chapter-cleanliness',
        en: 'Cleanliness',
        ur: 'صفائی',
        lessons: [
          direct('Wash hands', 'ہاتھ دھونے', 'Wash your hands before eating.', 'Khane se pehle haath dho lein.', 'Tap the soap.', 'Sabun chhuyein.',
            [option('Soap', 'صابن'), option('Brush', 'برش'), option('Towel', 'تویہ')], 0,
            'Soap cleans your hands.', 'Sabun haath saaf karta hai.', ['GRADE1']),
          direct('Brush teeth', 'دانت brushing', 'Brush your teeth daily.', 'Rozana daant brush karein.', 'Tap the toothbrush.', 'Daant brush chhuyein.',
            [option('Toothbrush', 'دانت brush'), option('Comb', 'کنگھی'), option('Soap', 'صابن')], 0,
            'Brushing keeps teeth clean.', 'Brush daant saaf rakhti hai.', ['GRADE1']),
          direct('Bath', 'غسل', 'Take a bath every day.', 'Rozana ghuslein.', 'Tap the soap.', 'Sabun chhuyein.',
            [option('Soap', 'صابن'), option('Bucket', 'balty'), option('Comb', 'کنگھی')], 0,
            'Bathing keeps us fresh.', 'Ghuslay se hum taza rehte hain.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 11. Life Skills — manners
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v11',
    subjectId: 'subject-life-p11',
    subjectEn: 'Life Skills',
    subjectUr: ' زندگی ke skills',
    classesBand: ['KINDERGARTEN', 'ADVANCED'],
    chapters: [
      {
        id: 'chapter-manners',
        en: 'Good Manners',
        ur: 'اچھی عادات',
        lessons: [
          direct('Thank you', 'شکریہ', 'Say thank you when someone helps.', 'Jab koi madad kare to Shukriya kehiyein.', 'Tap Thank you.', 'Shukriya chhuyein.',
            [option('Thank you', 'شکریہ'), option('Sorry', 'معاف کیجیے'), option('Please', 'براہ کرم')], 0,
            'Say thank you to be polite.', 'Nazdiki hone ke liye Shukriya kehiyein.', ['KINDERGARTEN']),
          direct('Sorry', 'معاف کیجیے', 'Say sorry after a mistake.', 'Ghalti ke baad Maaf kijiye.', 'Tap Sorry.', 'Maaf kijiye chhuyein.',
            [option('Sorry', 'معاف کیجیے'), option('Please', 'براہ کرم'), option('Thank you', 'شکریہ')], 0,
            'Sorry fixes mistakes.', 'Maaf galti dur kar deta hai.', ['ADVANCED']),
          direct('Please', 'براہ کرم', 'Say please when you ask.', 'Maangte waqt Barah-e-karam kehiyein.', 'Tap Please.', 'Barah-e-karam chhuyein.',
            [option('Please', 'براہ کرم'), option('Sorry', 'معاف کیجیے'), option('Thank you', 'شکریہ')], 0,
            'Please makes requests polite.', 'Barah-e-karam maang ko narm banata hai.', ['KINDERGARTEN']),
          direct('Excuse me', 'معاف کیجیے... no معاف کیجئے گا', 'Say excuse me to pass.', 'Guzeer hone ke liye Maaf kijiye.', 'Tap Excuse me.', 'Maaf kijiye chhuyein.',
            [option('Excuse me', 'معاف کیجیے'), option('Sorry', 'مف'), option('Please', 'براہ کرم')], 0,
            'Excuse me clears the way.', 'Maaf kijiye se rasta khali hota hai.', ['ADVANCED']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 12. Social Studies — family, school
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v12',
    subjectId: 'subject-social-p12',
    subjectEn: 'Social Studies',
    subjectUr: 'سماجی mutalia',
    classesBand: ['ADVANCED', 'GRADE1'],
    chapters: [
      {
        id: 'chapter-family-school',
        en: 'Family and School',
        ur: 'خانداں اور اسکول',
        lessons: [
          direct('My family', 'میرا خانداں', 'Family loves and cares.', 'Khandan pyar aur dekh-bhal karta hai.', 'Tap Family.', 'Khandan chhuyein.',
            [option('Family', 'خانداں'), option('School', 'اسکول'), option('Park', 'پارک')], 0,
            'Parents and siblings are family.', 'Walidain aur behen-bhai khandan hain.', ['ADVANCED']),
          direct('My school', 'میرا اسکول', 'We learn at school.', 'Hum school mein seekhte hain.', 'Tap School.', 'School chhuyein.',
            [option('School', 'اسکول'), option('Hospital', 'ہسپتال'), option('Market', 'مارکیٹ')], 0,
            'Teachers teach in school.', 'Ustad school mein sikhate hain.', ['GRADE1']),
          direct('Teacher', 'استاد', 'The teacher helps us learn.', 'Ustad humein seekhne mein madad karta hai.', 'Tap Teacher.', 'Ustad chhuyein.',
            [option('Teacher', 'استاد'), option('Doctor', 'ڈاکٹر'), option('Shopkeeper', 'دکان دار')], 0,
            'Respect your teacher.', 'Apne ustad ki izzat karein.', ['ADVANCED']),
          direct('Friend', 'دوست', 'A friend plays and shares.', 'Dost khelta hai aur baant-ta hai.', 'Tap Friend.', 'Dost chhuyein.',
            [option('Friend', 'دوست'), option('Teacher', 'استاد'), option('Family', 'خانداں')], 0,
            'Friends make us happy.', 'Dost humein khush rakhte hain.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 13. Rhymes
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v13',
    subjectId: 'subject-rhymes-p13',
    subjectEn: 'Rhymes',
    subjectUr: 'نظ̣میں',
    classesBand: ['PLAYGROUP', 'NURSERY'],
    chapters: [
      {
        id: 'chapter-rhymes',
        en: 'Nursery Rhymes',
        ur: 'بچوں کی نظ̣میں',
        lessons: [
          direct('Twinkle Twinkle', 'چمک چمک', 'Twinkle, twinkle, little star.', 'Chamak chamak, chota sitara.', 'Tap the star.', 'Sitara chhuyein.',
            [option('Star', 'ستارہ'), option('Moon', 'چاند'), option('Sun', 'سورج')], 0,
            'The star twinkles at night.', 'Raat ko sitara chamakta hai.', ['PLAYGROUP', 'NURSERY']),
          direct('Baa Baa Black Sheep', 'بلا بک بلیک کھیڑ', 'Baa baa black sheep.', 'Baa baa black sheep.', 'Tap the sheep.', 'Bhair chhuyein.',
            [option('Sheep', 'بھیڑ'), option('Cow', 'گائے'), option('Goat', 'بakra')], 0,
            'Sheep give wool.', 'Bhair oon deti hai.', ['NURSERY']),
          direct('Johnny Johnny', 'جانی جانی', 'Johnny, Johnny.', 'Johnny, Johnny.', 'Tap Johnny.', 'Johnny chhuyein.',
            [option('Johnny', 'جانی'), option('Momo', 'مومو'), option('Alif', 'الف')], 0,
            'Johnny is a little boy.', 'Johnny ek chota larka hai.', ['PLAYGROUP', 'NURSERY']),
          direct('ABC Song', 'A B C گیت', 'A B C D E F G.', 'A B C D E F G.', 'Tap the letter A.', 'Harf A chhuyein.',
            [option('A', 'A'), option('B', 'B'), option('C', 'C')], 0,
            'Sing the ABC song.', 'ABC gaana gaaiye.', ['PLAYGROUP', 'NURSERY']),
          direct('Wheels on the Bus', 'باز کی پہیے', 'The wheels on the bus go round and round.', 'Bus ke chakkar ghoomte hain.', 'Tap the bus.', 'Bus chhuyein.',
            [option('Bus', 'باس'), option('Car', 'کار'), option('Bike', 'بائیک')], 0,
            'The bus takes us to school.', 'Bus humein school le jaati hai.', ['NURSERY']),
          direct('Incy Wincy Spider', 'مکڑی', 'Incy Wincy spider climbed up.', 'Makri upar chadhi.', 'Tap the spider.', 'Makri chhuyein.',
            [option('Spider', 'مکڑی'), option('Ant', 'چیونٹی'), option('Bee', 'شہد کی مکھی')], 0,
            'The spider spins a web.', 'Makri jaala baanti hai.', ['NURSERY']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 14. Health & Physical Education — hygiene, nutrition, movement, safety
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v14',
    subjectId: 'subject-health-p14',
    subjectEn: 'Health & Exercise',
    subjectUr: 'Sehat aur Warzish',
    classesBand: ['PLAYGROUP', 'NURSERY'],
    chapters: [
      {
        id: 'chapter-clean-fresh',
        en: 'Clean & Fresh',
        ur: 'Safai',
        lessons: [
          direct('Wash Your Hands', 'Haath dhoiye', 'Wet hands, soap, scrub, rinse, dry — five steps.', 'Geelay haath, sabun, ragarna, dhona, sukana — paanch steps.',
            'Tap the soap.', 'Sabun chhuyein.',
            [option('Soap', 'sabun'), option('Ball', 'gend'), option('Shoe', 'joota')], 0,
            'Soap kills germs.', 'Sabun keede-khotay khatam karta hai.', ['PLAYGROUP', 'NURSERY']),
          direct('Brush Twice a Day', 'Din mein do baar brush', 'Brush your teeth morning and night.', 'Subah aur raat daant brush karein.',
            'Tap the toothbrush.', 'Brush chhuyein.',
            [option('Toothbrush', 'brush'), option('Spoon', 'chamcha'), option('Cap', 'topi')], 0,
            'Brushing keeps teeth strong.', 'Brush se daant mazboot rehte hain.', ['PLAYGROUP', 'NURSERY']),
          direct('Clean Body, Happy Me', 'Saaf jism, khush main', 'A bath keeps your body clean.', 'Nahana jism ko saaf rakhta hai.',
            'Tap the water drop.', 'Paani ki boond chhuyein.',
            [option('Water drop', 'paani ki boond'), option('Rock', 'chattan'), option('Chair', 'kursi')], 0,
            'We bath to stay fresh.', 'Taza rehne ke liye hum nahate hain.', ['NURSERY', 'KINDERGARTEN']),
          direct('Short Nails, Safe Hands', 'Chhote nakhun', 'Cut nails stay clean and safe.', 'Chhote nakhun saaf aur mehfooz rehte hain.',
            'Tap the nail cutter.', 'Nail cutter chhuyein.',
            [option('Nail cutter', 'nail cutter'), option('Toy car', 'khilona gaari'), option('Leaf', 'patta')], 0,
            'Long nails hide germs.', 'Lambe nakhun keede chhupate hain.', ['KINDERGARTEN']),
          direct('Tissue Please', 'Tissue istemal karein', 'Use a tissue when you sneeze.', 'Cheenkte waqt tissue istemal karein.',
            'Tap the tissue.', 'Tissue chhuyein.',
            [option('Tissue', 'tissue'), option('Plate', 'thali'), option('Book', 'kitab')], 0,
            'A tissue catches germs.', 'Tissue keede rokta hai.', ['KINDERGARTEN', 'ADVANCED']),
          direct('My Hygiene Day', 'Meri safai ka din', 'Wash, brush, bath, clean nails — every day.', 'Dhona, brush, nahana, nakhun — har din.',
            'Tap the first hygiene step.', 'Pehla safai step chhuyein.',
            [option('Wash hands', 'haath dhona'), option('Sleep', 'sona'), option('Play', 'khelna')], 0,
            'Start the day with clean hands.', 'Din saaf haathon se shuru karein.', ['ADVANCED', 'GRADE1']),
        ],
      },
      {
        id: 'chapter-healthy-plates',
        en: 'Healthy Plates',
        ur: 'Sehatmand khana',
        lessons: [
          direct('Fruits Are Sweet', 'Phal meethay', 'Fruits give vitamins and energy.', 'Phal vitamins aur taaqat dete hain.',
            'Tap the apple.', 'Seb chhuyein.',
            [option('Apple', 'seb'), option('Ball', 'gend'), option('Book', 'kitab')], 0,
            'An apple a day is healthy.', 'Roz ek seb sehatmand hai.', ['PLAYGROUP', 'NURSERY']),
          direct('Eat Your Veggies', 'Sabzi khaiye', 'Vegetables make your body strong.', 'Sabzi jism ko mazboot banati hai.',
            'Tap the carrot.', 'Gaajar chhuyein.',
            [option('Carrot', 'gaajar'), option('Candy', 'candy'), option('Balloon', 'gubbara')], 0,
            'Carrots are good for eyes.', 'Gaajar aankhon ke liye achi hai.', ['NURSERY']),
          direct('Water Is Best', 'Paani behtar', 'Drink water when you are thirsty.', 'Pyas lage to paani piyein.',
            'Tap the glass of water.', 'Paani ka glass chhuyein.',
            [option('Water', 'paani'), option('Juice box', 'juice box'), option('Soda', 'soda')], 0,
            'Water has no sugar.', 'Paani mein cheeni nahi hoti.', ['NURSERY', 'KINDERGARTEN']),
          direct('Milk Makes Bones', 'Doodh haddiyon ko', 'Milk builds strong bones.', 'Doodh haddiyan mazboot banata hai.',
            'Tap the milk glass.', 'Doodh ka glass chhuyein.',
            [option('Milk', 'doodh'), option('Chips', 'chips'), option('Bubble', 'bulbulay')], 0,
            'Calcium in milk helps bones.', 'Doodh ka calcium haddiyon ke kaam aata hai.', ['KINDERGARTEN']),
          direct('Breakfast First', 'Pehle nashta', 'Breakfast gives morning energy.', 'Nashta subah ko taaqat deta hai.',
            'Tap the breakfast plate.', 'Nashta plate chhuyein.',
            [option('Breakfast plate', 'nashta'), option('Pillow', 'takiya'), option('Cycle', 'cycle')], 0,
            'Never skip breakfast.', 'Nashta kabhi na chhodein.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Build a Balanced Plate', 'Balance plate banao', 'Half veggies, quarter grains, quarter protein.', 'Aadhi sabzi, chauthai roti, chauthai protein.',
            'Tap the veggie half.', 'Sabzi wala hissa chhuyein.',
            [option('Veggies', 'sabzi'), option('Sweets', 'mithai'), option('Water', 'paani')], 0,
            'A balanced plate feeds every part of you.', 'Balance plate har hisse ko taqat deta hai.', ['ADVANCED', 'GRADE1']),
        ],
      },
      {
        id: 'chapter-move-balance',
        en: 'Move & Balance',
        ur: 'Harkat aur tawazun',
        lessons: [
          direct('Morning Stretch', 'Subah ki stretch', 'Reach up high, then touch your toes.', 'Upar ungli uthao, phir paon chhoo.',
            'Tap the stretch.', 'Stretch chhuyein.',
            [option('Stretch', 'stretch'), option('Sleep', 'neend'), option('Chair', 'kursi')], 0,
            'Stretching wakes the body.', 'Stretch jism ko jagati hai.', ['PLAYGROUP', 'NURSERY']),
          direct('Hop and Stop', 'Kudo aur ruko', 'Hop three times, then freeze.', 'Teen baar kudo, phir ruk jao.',
            'Tap the hopping kid.', 'Koodta bacha chhuyein.',
            [option('Hop', 'koodna'), option('Read', 'parhna'), option('Draw', 'banana')], 0,
            'Hopping builds strong legs.', 'Koodne se taangein mazboot hoti hain.', ['NURSERY', 'KINDERGARTEN']),
          direct('Catch and Throw', 'Pakro aur phenko', 'Throw the ball, then catch it.', 'Gend phenko, phir pakro.',
            'Tap the ball.', 'Gend chhuyein.',
            [option('Ball', 'gend'), option('Stone', 'patthar'), option('Feather', 'pankh')], 0,
            'Catching trains your eyes and hands.', 'Pakarna aankhein aur haath train karta hai.', ['KINDERGARTEN']),
          direct('Balance Line', 'Tawazun ki lakeer', 'Walk on the line, arms out, steady.', 'Lakeer pe chalo, haath bahar, santulit.',
            'Tap the balance line.', 'Tawazun ki lakeer chhuyein.',
            [option('Balance line', 'lakeer'), option('Wall', 'deewar'), option('Roof', 'chhat')], 0,
            'Balancing trains your body control.', 'Tawazun jism ka control sikhata hai.', ['ADVANCED']),
          direct('My Daily Exercise', 'Meri rozana warzish', 'Stretch, hop, catch — ten minutes every day.', 'Stretch, koodna, pakarna — roz dus minute.',
            'Tap the exercise plan.', 'Warzish ka plan chhuyein.',
            [option('Exercise plan', 'warzish plan'), option('Cartoon', 'cartoon'), option('Candy', 'candy')], 0,
            'Daily play keeps the heart happy.', 'Roz khel dil ko khush rakhta hai.', ['GRADE1']),
        ],
      },
      {
        id: 'chapter-safe-me',
        en: 'Safe Me',
        ur: 'Mera suraksha',
        lessons: [
          direct('Hold a Grown-up', 'Baray ka haath', 'Hold a grown-up hand on the road.', 'Sadak par baray ka haath pakro.',
            'Tap the safe hand.', 'Mehfooz haath chhuyein.',
            [option('Grown-up hand', 'baray ka haath'), option('Ball', 'gend'), option('Balloon', 'gubbara')], 0,
            'Grown-ups keep you safe on roads.', 'Sadak par baray mehfooz rakhte hain.', ['PLAYGROUP', 'NURSERY']),
          direct('Look Left, Right', 'Dekho baayein daayein', 'Stop, look left, look right, then cross.', 'Ruko, baayein dekho, daayein dekho, phir par karo.',
            'Tap the crossing sign.', 'Crossing ka nishan chhuyein.',
            [option('Crossing', 'crossing'), option('Slide', 'slide'), option('Swing', 'jhoolla')], 0,
            'Cross only when the road is clear.', 'Sadak khali ho tabhi par karein.', ['KINDERGARTEN']),
          direct('Say No, Tell Fast', 'Naa kaho, jaldi batao', 'If touch feels bad, say no and tell a grown-up.', 'Agar touch bura lage, naa kaho aur baray ko batao.',
            'Tap the tell-a-grown-up button.', 'Baray ko batana chhuyein.',
            [option('Tell a grown-up', 'baray ko batao'), option('Hide', 'chhupna'), option('Wait', 'intezaar')], 0,
            'Your body belongs to you.', 'Aap ka jism aap ka hai.', ['KINDERGARTEN', 'ADVANCED']),
          direct('Safe at Home', 'Ghar par mehfooz', 'Knives, fire and medicine are for grown-ups.', 'Chakoo, aag aur dawa baray ke kaam hain.',
            'Tap what a child should not touch.', 'Bacha kya nahi chhoo sakta?',
            [option('Knife', 'chakoo'), option('Ball', 'gend'), option('Crayon', 'crayon')], 0,
            'Dangerous things need grown-ups.', 'Khatreeli cheezon ka kaam baray ka hai.', ['ADVANCED']),
          direct('My Safety Plan', 'Meri suraksha plan', 'Know your name, your guardian, and your address.', 'Apna naam, apna guardian aur pata yaad rakho.',
            'Tap the safety helper.', 'Suraksha helper chhuyein.',
            [option('Guardian', 'guardian'), option('Cartoon', 'cartoon'), option('Game', 'game')], 0,
            'If lost, find a helper and tell your name.', 'Kho jao to helper dhoondo aur naam batao.', ['GRADE1']),
        ],
      },
    ],
  },
  // ------------------------------------------------------------------
  // 15. Communication & Speaking — conversation, expression, storytelling
  // ------------------------------------------------------------------
  {
    packId: 'core-en-ur-v15',
    subjectId: 'subject-communication-p15',
    subjectEn: 'Speaking',
    subjectUr: 'Gujjar',
    classesBand: ['PLAYGROUP', 'NURSERY'],
    chapters: [
      {
        id: 'chapter-hello-goodbye',
        en: 'Hello & Goodbye',
        ur: 'Salam aur Khuda Hafiz',
        lessons: [
          direct('Assalam-o-Alaikum', 'Salam', 'Greet with Assalam-o-Alaikum.', 'Assalam-o-Alaikum se salam karein.',
            'Tap the greeting.', 'Salam chhuyein.',
            [option('Assalam-o-Alaikum', 'salam'), option('Ball', 'gend'), option('Shoe', 'joota')], 0,
            'Salam is our beautiful greeting.', 'Salam hamare pyare andaaz hai.', ['PLAYGROUP', 'NURSERY']),
          direct('My Name Is…', 'Mera naam…', 'Say: my name is…', 'Kaho: mera naam hai…',
            'Tap the words for your name.', 'Apne naam ke alfaz chhuyein.',
            [option('My name', 'mera naam'), option('Your shoe', 'aap ka joota'), option('The sky', 'aasmaan')], 0,
            'Tell your name to make friends.', 'Naam batane se dost bante hain.', ['PLAYGROUP', 'NURSERY']),
          direct('Please & Thank You', 'Please aur Shukriya', 'Please to ask, thank you to thank.', 'Maangne ke liye please, shukriya kehne ke liye.',
            'Tap the polite word.', 'Badtiya alfaz chhuyein.',
            [option('Thank you', 'shukriya'), option('Gimme', 'de do jaldi'), option('Mine', 'mera hai')], 0,
            'Polite words open hearts.', 'Badtiya alfaz dil jeete hain.', ['NURSERY', 'KINDERGARTEN']),
          direct('Goodbye, See You', 'Khuda Hafiz', 'Say goodbye with a smile.', 'Muskura kar khuda hafiz kahein.',
            'Tap the goodbye word.', 'Alwida ka alfaz chhuyein.',
            [option('Khuda Hafiz', 'khuda hafiz'), option('Pizza', 'pizza'), option('Moon', 'chand')], 0,
            'Kind goodbyes end the day well.', 'Pyari alwida din ko acha khatam karti hai.', ['NURSERY']),
        ],
      },
      {
        id: 'chapter-my-turn-to-talk',
        en: 'My Turn to Talk',
        ur: 'Meri baari',
        lessons: [
          direct('I See a Cat', 'Main billi dekhti hoon', 'Say a full sentence: I see a cat.', 'Poora jumla: main billi dekhti hoon.',
            'Tap the full sentence.', 'Poora jumla chhuyein.',
            [option('I see a cat.', 'main billi dekhti hoon.'), option('Cat.', 'billi.'), option('Run.', 'bhago.')], 0,
            'Full sentences share big ideas.', 'Poore jumle bare khayal batate hain.', ['NURSERY', 'KINDERGARTEN']),
          direct('Show and Tell: My Toy', 'Meri cheez dikhaao', 'Name your toy and say one thing about it.', 'Apni cheez ka naam batao aur ek baat kaho.',
            'Tap the first show-and-tell words.', 'Show and tell ke pehle alfaz chhuyein.',
            [option('This is my…', 'yeh meri… hai'), option('Go away…', 'bhaago…'), option('Eat it…', 'kha lo…')], 0,
            'Start with: this is my…', 'Shuru karo: yeh meri… hai.', ['KINDERGARTEN']),
          direct('Describe It!', 'Bayan karo', 'Say the color, the size, then the name.', 'Rang, size, phir naam batao.',
            'Tap the describing order.', 'Bayan ka tarteeb chhuyein.',
            [option('Color, size, name', 'rang, size, naam'), option('Name only', 'sirf naam'), option('Silence', 'khamoshi')], 0,
            'Three clues describe it well.', 'Teen ishaarat cheez ko bayan karte hain.', ['ADVANCED']),
          direct('My Feelings Out Loud', 'Meri feelings', 'Say: I feel happy when…', 'Kaho: mujhe khushi hoti hai jab…',
            'Tap the feelings sentence starter.', 'Feelings jumla starter chhuyein.',
            [option('I feel…', 'mujhe… lagta hai'), option('You are…', 'aap… ho'), option('It is…', 'yeh… hai')], 0,
            'Naming feelings helps friends understand.', 'Feelings batane se dost samajhte hain.', ['ADVANCED', 'GRADE1']),
          direct('My One-Minute Talk', 'Meri ek minute baat', 'Pick a topic, say three sentences.', 'Ek topic chuno, teen jumle kaho.',
            'Tap the talk plan.', 'Baat ka plan chhuyein.',
            [option('Topic, 3 sentences', 'topic, teen jumle'), option('One word', 'ek lafz'), option('Whisper', 'dheere')], 0,
            'A plan makes talking easy.', 'Plan se baat asaan hoti hai.', ['GRADE1']),
        ],
      },
      {
        id: 'chapter-question-time',
        en: 'Question Time',
        ur: 'Sawal ka waqt',
        lessons: [
          direct('What Is This?', 'Yeh kya hai?', 'Ask: what is this?', 'Poochho: yeh kya hai?',
            'Tap the question.', 'Sawal chhuyein.',
            [option('What is this?', 'yeh kya hai?'), option('This is red.', 'yeh laal hai.'), option('Hi!', 'salam!')], 0,
            'Questions help us learn.', 'Sawal seekhne mein madad karte hain.', ['NURSERY', 'KINDERGARTEN']),
          direct('Who Is Helping?', 'Kaun madad kar raha hai?', 'Ask: who is helping you?', 'Poochho: kaun madad kar raha hai?',
            'Tap the who question.', 'Kaun wala sawal chhuyein.',
            [option('Who?', 'kaun?'), option('What?', 'kya?'), option('Banana?', 'kela?')], 0,
            'Who asks about people.', 'Kaun logon ke baare mein poochta hai.', ['KINDERGARTEN']),
          direct('Where Is It?', 'Yeh kahan hai?', 'Ask: where is my bag?', 'Poochho: mera bag kahan hai?',
            'Tap the where question.', 'Kahan wala sawal chhuyein.',
            [option('Where?', 'kahan?'), option('Why?', 'kyun?'), option('Yummy?', 'mazedaar?')], 0,
            'Where asks about places.', 'Kahan jagah ke baare mein poochta hai.', ['ADVANCED']),
          direct('The Interview Game', 'Interview khel', 'Ask two questions, then listen to the answer.', 'Do sawal poochho, phir jawab suno.',
            'Tap the first interview question.', 'Interview ka pehla sawal chhuyein.',
            [option('What do you like?', 'aap ko kya pasand hai?'), option('Go home!', 'ghar jao!'), option('My ball.', 'meri gend.')], 0,
            'Good questions start good talks.', 'Achay sawal achi baatein shuru karte hain.', ['GRADE1']),
        ],
      },
      {
        id: 'chapter-tell-the-story',
        en: 'Tell the Story',
        ur: 'Kahani sunao',
        lessons: [
          direct('First, Next, Last', 'Pehle, phir, aakhir', 'Tell three events in order.', 'Teen baatein tarteeb se kaho.',
            'Tap the first word of a story.', 'Kahani ka pehla lafz chhuyein.',
            [option('First', 'pehle'), option('Last', 'aakhir'), option('Maybe', 'shayad')], 0,
            'Stories have an order.', 'Kahaniyon ki tarteeb hoti hai.', ['KINDERGARTEN']),
          direct('Retell Momo Story', 'Momo ki kahani', 'Retell: Momo waved, hopped, and smiled.', 'Dohraao: Momo ne haath hilaya, kooda, muskuraya.',
            'Tap what Momo did first.', 'Momo ne pehle kya kiya?',
            [option('Waved', 'haath hilaya'), option('Slept', 'so gaya'), option('Ate rocks', 'patthar khaye')], 0,
            'Retelling remembers the order.', 'Dohraane se tarteeb yaad rehti hai.', ['ADVANCED']),
          direct('A New Ending', 'Naya anjaam', 'Change the story ending: and then…', 'Kahani ka anjaam badlo: phir…',
            'Tap the words for a new ending.', 'Naye anjaam ke alfaz chhuyein.',
            [option('And then…', 'phir…'), option('The end, no more', 'khatam, aur nahi'), option('I forgot', 'bhool gaya')], 0,
            'New endings make new stories.', 'Naye anjaam nayi kahani banate hain.', ['GRADE1']),
          direct('Act It Out', 'Ada karo', 'Tell it with your face and hands.', 'Chehray aur haathon se sunao.',
            'Tap the acting helper.', 'Acting wala helper chhuyein.',
            [option('Face + hands', 'chehra + haath'), option('Eyes closed', 'aankhein band'), option('Book only', 'sirf kitab')], 0,
            'Acting makes stories alive.', 'Acting kahani ko zinda banati hai.', ['GRADE1']),
        ],
      },
    ],
  },
];

// ---------------------------------------------------------------------------
// Pack assembly
// ---------------------------------------------------------------------------

function expandLesson(spec, item, idBase) {
  const t = spec.expand;
  const classes = t.classes || spec.classesBand || ['PLAYGROUP'];
  const options = Array.isArray(t.options) ? t.options : t.options(item);
  const correct = typeof t.correct === 'function' ? t.correct(item) : t.correct;
  return {
    id: idBase,
    title: T(t.titleEn(item), t.titleUr(item)),
    classes,
    steps: [
      stepTeach(`${idBase}-t1`, t.teachEn(item), t.teachUr(item)),
      stepPick(`${idBase}-p1`, t.askEn(item), t.askUr(item), options, correct, t.hintEn(item), t.hintUr(item)),
    ],
  };
}

function buildPack(subject) {
  const chapters = subject.chapters.map((chapter, ci) => {
    const lessonList = [];
    let li = 0;
    for (const spec of chapter.lessons) {
      if (spec.expand) {
        for (const item of spec.items) {
          lessonList.push(expandLesson(spec, item, `${subject.packId}-lesson-${ci + 1}-${li + 1}`));
          li++;
        }
      } else {
        lessonList.push({
          id: `${subject.packId}-lesson-${ci + 1}-${li + 1}`,
          title: T(spec.en, spec.ur),
          classes: spec.classes || subject.classesBand,
          steps: [
            stepTeach(`${subject.packId}-lesson-${ci + 1}-${li + 1}-t1`, spec.teach.en, spec.teach.ur),
            stepPick(`${subject.packId}-lesson-${ci + 1}-${li + 1}-p1`, spec.ask.en, spec.ask.ur, spec.options, spec.correct, spec.hint.en, spec.hint.ur),
          ],
        });
        li++;
      }
    }
    return {
      id: `${subject.packId}-chapter-${ci + 1}`,
      title: T(chapter.en, chapter.ur),
      lessons: lessonList,
    };
  });
  return { schemaVersion: 1, packId: subject.packId, subjects: [{ id: subject.subjectId, chapters }] };
}

function lessonCountOf(pack) {
  return pack.subjects.reduce((s, sub) => s + sub.chapters.reduce((c, ch) => c + ch.lessons.length, 0), 0);
}
function totalLessons(packs) { return packs.reduce((sum, p) => sum + lessonCountOf(p), 0); }

function validatePack(pack) {
  const problems = [];
  if (pack.schemaVersion !== 1) problems.push({ location: 'pack', message: `Unsupported schemaVersion: ${pack.schemaVersion}` });
  if (!pack.packId || pack.packId.trim() === '') problems.push({ location: 'pack', message: 'packId is blank' });
  if (!pack.subjects || pack.subjects.length === 0) problems.push({ location: 'pack', message: 'Pack has no subjects' });

  const validClasses = new Set(CLASSES);
  const subjectIds = [], chapterIds = [], lessonIds = [];

  for (const subject of pack.subjects) {
    subjectIds.push(subject.id);
    if (!subject.chapters || subject.chapters.length === 0) problems.push({ location: `subject/${subject.id}`, message: 'No chapters' });
    for (const chapter of subject.chapters) {
      chapterIds.push(chapter.id);
      if (!chapter.title.en.trim() || !chapter.title.ur.trim()) problems.push({ location: `chapter/${chapter.id} title`, message: 'missing bilingual text' });
      if (!chapter.lessons || chapter.lessons.length === 0) problems.push({ location: `chapter/${chapter.id}`, message: 'No lessons' });
      for (const lesson of chapter.lessons) {
        lessonIds.push(lesson.id);
        if (/review-?\d*$/.test(lesson.id) || lesson.id.includes('-review-')) {
        problems.push({ location: `lesson/${lesson.id}`, message: 'padded review lesson: content must be authored, not generated' });
      }
      if (!lesson.title.en.trim() || !lesson.title.ur.trim()) problems.push({ location: `lesson/${lesson.id} title`, message: 'missing bilingual text' });
        if (!lesson.classes || lesson.classes.length === 0) problems.push({ location: `lesson/${lesson.id}`, message: 'No class levels assigned' });
        lesson.classes.forEach(c => { if (!validClasses.has(c)) problems.push({ location: `lesson/${lesson.id}`, message: `Unknown class level: ${c}` }); });
        if (!lesson.steps || lesson.steps.length === 0) problems.push({ location: `lesson/${lesson.id}`, message: 'Lesson has no steps' });
        for (const step of lesson.steps) {
          if (step.type === 'teach') {
            if (!step.caption) problems.push({ location: `step/${step.id}`, message: 'teach step missing caption' });
            else if (!step.caption.en.trim() || !step.caption.ur.trim()) problems.push({ location: `step/${step.id} caption`, message: 'missing bilingual text' });
          } else if (step.type === 'pick') {
            if (!step.prompt) problems.push({ location: `step/${step.id}`, message: 'pick step missing prompt' });
            else if (!step.prompt.en.trim() || !step.prompt.ur.trim()) problems.push({ location: `step/${step.id} prompt`, message: 'missing bilingual text' });
            if (!step.hint) problems.push({ location: `step/${step.id}`, message: 'pick step missing hint' });
            else if (!step.hint.en.trim() || !step.hint.ur.trim()) problems.push({ location: `step/${step.id} hint`, message: 'missing bilingual text' });
            if (!step.options || step.options.length < 2) problems.push({ location: `step/${step.id}`, message: 'fewer than 2 options' });
            const oids = (step.options || []).map(o => o.id);
            if (oids.length !== new Set(oids).size) problems.push({ location: `step/${step.id}`, message: 'duplicate option ids' });
            if (!(step.correctIndex >= 0 && step.correctIndex < (step.options || []).length)) problems.push({ location: `step/${step.id}`, message: 'correctIndex out of range' });
            for (const o of step.options || []) {
              if (!o.label || !o.label.en.trim() || !o.label.ur.trim()) problems.push({ location: `step/${step.id} option ${o.id}`, message: 'missing bilingual text' });
            }
          } else {
            problems.push({ location: `step/${step.id}`, message: `Unknown step type: ${step.type}` });
          }
        }
      }
    }
  }

  [['subject', subjectIds], ['chapter', chapterIds], ['lesson', lessonIds]].forEach(([kind, ids]) => {
    const counts = {};
    for (const id of ids) counts[id] = (counts[id] || 0) + 1;
    for (const [id, c] of Object.entries(counts)) {
      if (c > 1) problems.push({ location: kind, message: `Duplicate ${kind} id: ${id}` });
    }
  });
  return problems;
}

// ---------------------------------------------------------------------------
// Main
// ---------------------------------------------------------------------------

/**
 * Appends the authored content-growth chapters (`extra-content.mjs`, `extra-content-batch2.mjs`)
 * to their subject.
 * Chapter ids are derived from the position (`<packId>-chapter-N`) exactly like every other
 * chapter, so an appended chapter needs no id bookkeeping here.
 */
function applyExtraChapters() {
  // Batch order is the chapter order in the pack: batch 1 first, then batch 2.
  const batches = [EXTRA_CHAPTERS, EXTRA_CHAPTERS_BATCH_2, EXTRA_CHAPTERS_BATCH_3, EXTRA_CHAPTERS_BATCH_4];
  for (const subject of SUBJECTS) {
    for (const batch of batches) {
      for (const chapter of batch[subject.packId] || []) subject.chapters.push(chapter);
    }
  }
}

function main() {
  const check = process.argv.includes('--check');
  applyExtraChapters();
  const packs = SUBJECTS.map(buildPack);
  let nLessons = totalLessons(packs);

  // No padding: if the authored content does not reach the expected count, that is a content
  // problem to fix in the specs, not something to invent lessons for.
  if (nLessons !== EXPECTED_LESSONS) {
    console.error(`Generated lesson count is ${nLessons}, expected ${EXPECTED_LESSONS}. Adjust content specs.`);
    process.exit(1);
  }

  if (check) {
    let problems = 0;
    let found = 0;
    let total = 0;
    for (let i = 1; i <= EXPECTED_PACKS; i++) {
      const file = path.join(OUT_DIR, `core-en-ur-v${i}.json`);
      if (!fs.existsSync(file)) {
        console.error(`MISSING: ${file}`);
        problems++;
        continue;
      }
      found++;
      let pack;
      try { pack = JSON.parse(fs.readFileSync(file, 'utf8')); } catch (e) {
        console.error(`UNPARSEABLE: core-en-ur-v${i}.json: ${e.message}`);
        problems++;
        continue;
      }
      const packProblems = validatePack(pack);
      const packLessons = lessonCountOf(pack);
      total += packLessons;
      if (packProblems.length > 0) {
        problems += packProblems.length;
        for (const p of packProblems) console.error(`core-en-ur-v${i}.json ${p.location}: ${p.message}`);
      }
    }
    if (found !== EXPECTED_PACKS) { console.error(`PACK COUNT: expected ${EXPECTED_PACKS}, found ${found}`); problems++; }
    if (total !== EXPECTED_LESSONS) { console.error(`LESSON COUNT: expected ${EXPECTED_LESSONS}, found ${total}`); problems++; }
    if (problems > 0) {
      console.error(`Content FAIL: ${found} packs, ${total} lessons, ${problems} error(s)`);
      process.exit(1);
    }
    console.log(`Content OK: ${EXPECTED_PACKS} packs, ${EXPECTED_LESSONS} lessons, 0 errors`);
    return;
  }

  if (nLessons !== EXPECTED_LESSONS) {
    console.error(`Generated lesson count is ${nLessons}, expected ${EXPECTED_LESSONS}. Adjust content specs.`);
    process.exit(1);
  }

  fs.mkdirSync(OUT_DIR, { recursive: true });
  for (const f of fs.readdirSync(OUT_DIR)) {
    if (/^core-en-ur-v\d+\.json$/.test(f)) fs.unlinkSync(path.join(OUT_DIR, f));
  }
  for (const pack of packs) {
    fs.writeFileSync(path.join(OUT_DIR, `${pack.packId}.json`), JSON.stringify(pack, null, 2) + '\n');
  }
  console.log(`Generated ${packs.length} packs, ${nLessons} lessons in ${OUT_DIR}`);
}

main();
