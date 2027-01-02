from PIL import Image, ImageFilter
import numpy as np
from collections import deque
import sys, os

def remove_checker(path, out_path, max_dim=460):
    img = Image.open(path).convert('RGB')
    a = np.asarray(img).astype(np.int16)
    h, w = a.shape[0], a.shape[1]
    r, g, b = a[...,0], a[...,1], a[...,2]
    mx = np.maximum(np.maximum(r,g),b); mn = np.minimum(np.minimum(r,g),b)
    neutral = (mx - mn) < 20
    mean = (r + g + b) / 3
    checkerish = neutral & (mean > 95) & (mean < 220)

    # BFS flood fill from border
    bg = np.zeros((h, w), bool)
    dq = deque()
    for x in range(w):
        for y in (0, h-1):
            if checkerish[y,x] and not bg[y,x]:
                bg[y,x] = True; dq.append((y,x))
    for y in range(h):
        for x in (0, w-1):
            if checkerish[y,x] and not bg[y,x]:
                bg[y,x] = True; dq.append((y,x))
    while dq:
        y, x = dq.popleft()
        for ny, nx in ((y-1,x),(y+1,x),(y,x-1),(y,x+1)):
            if 0 <= ny < h and 0 <= nx < w and not bg[ny,nx] and checkerish[ny,nx]:
                bg[ny,nx] = True; dq.append((ny,nx))

    # ring cleanup: near-background blend pixels become transparent
    dil = bg.copy()
    for _ in range(2):
        grow = dil.copy()
        grow[1:,:] |= dil[:-1,:]; grow[:-1,:] |= dil[1:,:]
        grow[:,1:] |= dil[:,:-1]; grow[:,:-1] |= dil[:,1:]
        dil = grow
    ring = dil & ~bg
    ry, rx = np.nonzero(ring)
    d128 = np.abs(a[ry,rx] - 128).sum(axis=1)
    d192 = np.abs(a[ry,rx] - 192).sum(axis=1)
    kill = (np.minimum(d128, d192) < 130)
    alpha = np.full((h,w), 255, np.uint8)
    alpha[bg] = 0
    alpha[ry[kill], rx[kill]] = 0

    alpha_img = Image.fromarray(alpha).filter(ImageFilter.GaussianBlur(0.8))
    rgba = img.convert('RGBA')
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

for name in ['char_abc','char_alif','char_bey','char_jeem']:
    p = f'app/src/main/res/drawable-nodpi/{name}.png'
    size, nbytes = remove_checker(p, p)
    img = Image.open(p)
    w,hh = img.size
    corners = [img.getpixel((2,2))[3], img.getpixel((w-3,2))[3], img.getpixel((2,hh-3))[3], img.getpixel((w-3,hh-3))[3]]
    center_a = img.getpixel((w//2, hh//2))[3]
    print(f'{name}: {img.mode} {img.size} {nbytes//1024}KB corner_alphas={corners} center_alpha={center_a}')
