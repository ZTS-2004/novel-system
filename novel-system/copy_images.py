# -*- coding: utf-8 -*-
"""复制论文图片到media目录并重命名"""
import os
import shutil

src_dir = r'd:\code\novel-system\张统帅毕业论文-基于SpringBoot的小说阅读平台系统的设计与实现 - 副本'
dst_dir = r'd:\code\novel-system\media'

# 图片映射: media目录中的文件名 -> 源目录中的文件名
image_map = {
    'image1.png': '图片 1.png',
    'image5.png': '图片 5.png',
    'image6.png': '图片 6.png',
    'image7.png': '图片 7.png',
    'image8.png': '图片 8.png',
    'image9.png': '图片 9.png',
    'image11.png': '图片 11.png',
    'image12.png': '图片 12.png',
    'image19.png': '图片 19.png',
    'image24.png': '图片 24.png',
    'image26.png': '图片 26.png',
    'image30.png': '图片 30.png',
    'image32.png': '图片 32.png',
    'image33.png': '图片 33.png',
    'image36.png': '图片 36.png',
}

os.makedirs(dst_dir, exist_ok=True)

for dst_name, src_name in image_map.items():
    src_path = os.path.join(src_dir, src_name)
    dst_path = os.path.join(dst_dir, dst_name)
    if os.path.exists(src_path):
        shutil.copy2(src_path, dst_path)
        print(f'已复制: {src_name} -> {dst_name}')
    else:
        print(f'未找到: {src_name}')

print('完成')
