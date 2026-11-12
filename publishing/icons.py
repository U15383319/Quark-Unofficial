"""Draws the Quark Woven / Zeta Woven / Quark Woven Oddities icons: a basket weave clipped to a letter shape, on a
32x32 pixel grid. Pure Python (no Pillow). Run from the repository root:

    python publishing/icons.py

It writes the 128x128 in-game icons (the "icon" of each fabric.mod.json) and the 512x512 logos for the mod pages
(publishing/*/logo.png)."""
import math, os, struct, zlib

N = 32

def hexc(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

CLEAR = (0, 0, 0, 0)

def png(path, px, scale):
    size = N * scale
    raw = bytearray()
    for y in range(size):
        raw.append(0)
        for x in range(size):
            raw.extend(px[y // scale][x // scale])
    def chunk(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    data = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', size, size, 8, 6, 0, 0, 0)) \
        + chunk(b'IDAT', zlib.compress(bytes(raw), 9)) + chunk(b'IEND', b'')
    with open(path, 'wb') as f:
        f.write(data)

def rounded_square(x, y, r=5):
    # inside a 32x32 square with corners rounded by r
    cx = min(max(x, r), N - 1 - r)
    cy = min(max(y, r), N - 1 - r)
    return (x - cx) ** 2 + (y - cy) ** 2 <= r * r + 1

def weave(x, y, a, b):
    """basket weave: 4px strands, alternating over/under; a = horizontal strand colours, b = vertical"""
    cx, cy = x // 4, y // 4
    ox, oy = x % 4, y % 4
    if (cx + cy) % 2 == 0:
        base, light, dark = a
        return light if oy == 0 else dark if oy == 3 else base
    base, light, dark = b
    return light if ox == 0 else dark if ox == 3 else base

def draw(shape, a, b, bg, rim, outline):
    px = [[CLEAR] * N for _ in range(N)]
    inside = [[shape(x, y) for x in range(N)] for y in range(N)]
    for y in range(N):
        for x in range(N):
            if not rounded_square(x, y):
                continue
            edge = not (rounded_square(x - 1, y) and rounded_square(x + 1, y) and rounded_square(x, y - 1) and rounded_square(x, y + 1))
            px[y][x] = rim if edge else bg
    for y in range(N):
        for x in range(N):
            if inside[y][x]:
                px[y][x] = weave(x, y, a, b)
            elif any(0 <= x + dx < N and 0 <= y + dy < N and inside[y + dy][x + dx]
                     for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                if rounded_square(x, y):
                    px[y][x] = outline
    return px

def ring(x, y, cx=15.5, cy=15.5, ro=11.6, ri=5.6):
    d = math.hypot(x - cx, y - cy)
    return ri <= d <= ro

def letter_q(x, y):
    tail = 19 <= x <= 27 and 19 <= y <= 27 and abs((x - y)) <= 2
    return ring(x, y, 14.5, 14.5, 11.0, 5.2) or tail

def letter_o(x, y):
    return ring(x, y)

def letter_z(x, y):
    if not (5 <= x <= 26 and 5 <= y <= 26):
        return False
    if y <= 9 or y >= 22:
        return True
    # diagonal from top right to bottom left, 6px wide
    return abs((x + y) - 31) <= 3

GREEN = (hexc('#4f9d69'), hexc('#7cc48f'), hexc('#2f6b45'))
CREAM = (hexc('#e9dcb5'), hexc('#fff4d6'), hexc('#b9a77c'))
PURPLE = (hexc('#8a5fb8'), hexc('#b28ddc'), hexc('#5d3c85'))
BLUE = (hexc('#4a7fc0'), hexc('#7eaee6'), hexc('#2f5689'))
BG = hexc('#26302b')
RIM = hexc('#3b4a42')
OUTLINE = hexc('#141a17')

ICONS = {
    # page folder: (letter shape, colour of the horizontal strands, in-game icon)
    'quark-woven': (letter_q, GREEN, 'src/main/resources/assets/quark/icon.png'),
    'zeta-woven': (letter_z, BLUE, 'zeta/src/main/resources/assets/zeta/icon.png'),
    'quark-woven-oddities': (letter_o, PURPLE, 'oddities/src/main/resources/assets/quarkoddities/icon.png'),
}

for name, (letter, strands, icon) in ICONS.items():
    px = draw(letter, strands, CREAM, BG, RIM, OUTLINE)
    png(icon, px, 4)
    os.makedirs(os.path.join('publishing', name), exist_ok=True)
    png(os.path.join('publishing', name, 'logo.png'), px, 16)
print('ok')
