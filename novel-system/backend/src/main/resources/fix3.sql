USE novel_system;
UPDATE novel SET intro = '这是一部精彩的小说，讲述了一个扣人心弦的故事。情节跌宕起伏，人物形象鲜明，值得一读。' WHERE TRIM(intro) = '';
