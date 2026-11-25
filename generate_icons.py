"""生成小程序TabBar图标"""
import struct
import zlib
import os

def create_png(width, height, draw_func, filepath):
    """创建一个简单的PNG图标"""
    # 生成像素数据
    raw_data = b''
    for y in range(height):
        raw_data += b'\x00'  # filter byte
        for x in range(width):
            r, g, b, a = draw_func(x, y, width, height)
            raw_data += struct.pack('BBBB', r, g, b, a)
    
    def make_chunk(chunk_type, data):
        chunk = chunk_type + data
        crc = struct.pack('>I', zlib.crc32(chunk) & 0xffffffff)
        return struct.pack('>I', len(data)) + chunk + crc
    
    # PNG文件
    png = b'\x89PNG\r\n\x1a\n'
    # IHDR
    ihdr_data = struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0)
    png += make_chunk(b'IHDR', ihdr_data)
    # IDAT
    compressed = zlib.compress(raw_data)
    png += make_chunk(b'IDAT', compressed)
    # IEND
    png += make_chunk(b'IEND', b'')
    
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    with open(filepath, 'wb') as f:
        f.write(png)

def distance(x1, y1, x2, y2):
    return ((x1-x2)**2 + (y1-y2)**2) ** 0.5

# ===== 首页图标 (房子) =====
def draw_home(x, y, w, h):
    cx, cy = w//2, h//2
    # 简单的房子形状
    # 三角形屋顶
    if y < h*0.45:
        roof_y = h*0.15 + (h*0.3) * abs(x - cx) / (w*0.45)
        if y >= roof_y and abs(x - cx) < w*0.45 * (1 - (y - h*0.15)/(h*0.3)) + 2:
            return (153, 153, 153, 255)
    # 方形房体
    if h*0.45 <= y <= h*0.85 and w*0.2 <= x <= w*0.8:
        # 门
        if h*0.55 <= y <= h*0.85 and w*0.4 <= x <= w*0.6:
            return (120, 120, 120, 255)
        return (153, 153, 153, 255)
    return (0, 0, 0, 0)

def draw_home_active(x, y, w, h):
    r, g, b, a = draw_home(x, y, w, h)
    if a > 0:
        return (25, 118, 210, 255)
    return (0, 0, 0, 0)

# ===== 分类图标 (网格) =====
def draw_category(x, y, w, h):
    margin = w * 0.15
    gap = w * 0.08
    box_w = (w - 2*margin - gap) / 2
    
    in_box = False
    # 四个方块
    for row in range(2):
        for col in range(2):
            bx = margin + col * (box_w + gap)
            by = margin + row * (box_w + gap)
            if bx <= x <= bx + box_w and by <= y <= by + box_w:
                in_box = True
    
    if in_box:
        return (153, 153, 153, 255)
    return (0, 0, 0, 0)

def draw_category_active(x, y, w, h):
    r, g, b, a = draw_category(x, y, w, h)
    if a > 0:
        return (25, 118, 210, 255)
    return (0, 0, 0, 0)

# ===== 购物车图标 (简化购物车) =====
def draw_cart(x, y, w, h):
    cx, cy = w//2, h//2
    # 购物袋形状
    margin_x = w * 0.2
    margin_top = h * 0.3
    margin_bottom = h * 0.15
    
    # 袋体
    if margin_top <= y <= h - margin_bottom and margin_x <= x <= w - margin_x:
        # 边框
        if y <= margin_top + 3 or y >= h - margin_bottom - 3 or x <= margin_x + 3 or x >= w - margin_x - 3:
            return (153, 153, 153, 255)
    
    # 手柄 (半圆弧)
    handle_r = w * 0.18
    handle_cx = w // 2
    handle_cy = margin_top
    d = distance(x, y, handle_cx, handle_cy)
    if abs(d - handle_r) < 2.5 and y < handle_cy:
        return (153, 153, 153, 255)
    
    return (0, 0, 0, 0)

def draw_cart_active(x, y, w, h):
    r, g, b, a = draw_cart(x, y, w, h)
    if a > 0:
        return (25, 118, 210, 255)
    return (0, 0, 0, 0)

# ===== 我的图标 (人形) =====
def draw_my(x, y, w, h):
    cx = w // 2
    # 头部圆形
    head_cy = h * 0.3
    head_r = w * 0.17
    if distance(x, y, cx, head_cy) <= head_r:
        return (153, 153, 153, 255)
    
    # 身体 (半椭圆)
    body_cy = h * 0.75
    body_rx = w * 0.35
    body_ry = h * 0.25
    dx = (x - cx) / body_rx
    dy = (y - body_cy) / body_ry
    if dx*dx + dy*dy <= 1 and y >= h * 0.5:
        return (153, 153, 153, 255)
    
    return (0, 0, 0, 0)

def draw_my_active(x, y, w, h):
    r, g, b, a = draw_my(x, y, w, h)
    if a > 0:
        return (25, 118, 210, 255)
    return (0, 0, 0, 0)

if __name__ == '__main__':
    base = r'e:\desk\三月份第四阶段\基于微信小程序的社区团购系统设计与实现\miniprogram\images\tab'
    size = 81  # 推荐尺寸
    
    icons = [
        ('home.png', draw_home),
        ('home-active.png', draw_home_active),
        ('category.png', draw_category),
        ('category-active.png', draw_category_active),
        ('cart.png', draw_cart),
        ('cart-active.png', draw_cart_active),
        ('my.png', draw_my),
        ('my-active.png', draw_my_active),
    ]
    
    for name, func in icons:
        filepath = os.path.join(base, name)
        create_png(size, size, func, filepath)
        print(f'Created: {name}')
    
    # 创建默认头像
    def draw_default_avatar(x, y, w, h):
        cx, cy = w//2, h//2
        d = distance(x, y, cx, cy)
        if d <= w//2:
            # 头部
            if distance(x, y, cx, h*0.35) <= w*0.18:
                return (255, 255, 255, 255)
            # 身体
            body_cx, body_cy = cx, h*0.78
            dx = (x - body_cx) / (w*0.32)
            dy = (y - body_cy) / (h*0.22)
            if dx*dx + dy*dy <= 1 and y >= h*0.55:
                return (255, 255, 255, 255)
            return (200, 200, 200, 255)
        return (0, 0, 0, 0)
    
    avatar_path = os.path.join(r'e:\desk\三月份第四阶段\基于微信小程序的社区团购系统设计与实现\miniprogram\images', 'default-avatar.png')
    create_png(120, 120, draw_default_avatar, avatar_path)
    print('Created: default-avatar.png')
    
    # 创建默认商品图
    def draw_default(x, y, w, h):
        return (238, 238, 238, 255)
    
    default_path = os.path.join(r'e:\desk\三月份第四阶段\基于微信小程序的社区团购系统设计与实现\miniprogram\images', 'default.png')
    create_png(120, 120, draw_default, default_path)
    print('Created: default.png')
    
    print('\nAll icons generated successfully!')
