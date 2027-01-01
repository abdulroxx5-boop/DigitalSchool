from PIL import Image, ImageFilter
import numpy as np
import os

def chroma_key(path, out_path, max_dim=640):
    img = Image.open(path).convert('RGB')
    a = np.asarray(img).astype(np.int16)
    h, w = a.shape[:2]
    r, g, b = a[...,0].astype(np.float32), a[...,1].astype(np.float32), a[...,2].astype(np.float32)

    # green-dominance score: how much greener than max(r,b)
    excess = g - np.maximum(r, b)
    # background if strongly green
    alpha = np.clip(255 - excess * 3.2, 0, 255).astype(np.uint8)

    # build soft alpha, then harden: fully kill clearly-green pixels
    strong_green = excess > 40
    alpha[strong_green] = 0
    keep = excess < 10
    alpha[keep] = np.maximum(alpha[keep], 255)

    # despill: on semi-transparent/edge pixels, clamp green to max(r,b)
    spill = (excess > 6) & ~strong_green
    g2 = g.copy()
    g2[spill] = np.maximum(r[spill], b[spill]) * 1.02

    rgb_out = np.stack([np.clip(r,0,255), np.clip(g2,0,255), np.clip(b,0,255)], axis=-1).astype(np.uint8)
    alpha_img = Image.fromarray(alpha).filter(ImageFilter.GaussianBlur(0.6))
    rgba = Image.fromarray(rgb_out).convert('RGBA')
    rgba.putalpha(alpha_img)

    bbox = alpha_img.point(lambda v: 255 if v > 8 else 0).getbbox()
    if bbox:
        pad = 6
        bbox = (max(0,bbox[0]-pad), max(0,bbox[1]-pad), min(w,bbox[2]+pad), min(h,bbox[3]+pad))
        rgba = rgba.crop(bbox)
    cw, ch = rgba.size
    scale = min(1.0, max_dim / max(cw, ch))
    if scale < 1.0:
        rgba = rgba.resize((int(cw*scale), int(ch*scale)), Image.LANCZOS)
    rgba.save(out_path, optimize=True)
    return rgba.size, os.path.getsize(out_path)

for name in ['char_haroon','char_zimal','char_momo','char_kiki','char_bibi']:
    p = f'app/src/main/res/drawable-nodpi/{name}.png'
    size, nbytes = chroma_key(p, p)
    img = Image.open(p)
    w,hh = img.size
    corners = [img.getpixel((2,2))[3], img.getpixel((w-3,2))[3], img.getpixel((2,hh-3))[3], img.getpixel((w-3,hh-3))[3]]
    center_a = img.getpixel((w//2, hh//2))[3]
    print(f'{name}: {img.mode} {img.size} {nbytes//1024}KB corner_alphas={corners} center_alpha={center_a}')
