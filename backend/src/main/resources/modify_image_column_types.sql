-- 修改 products 表的 image 字段类型，支持存储 Base64 图片数据
ALTER TABLE products MODIFY COLUMN image LONGTEXT COMMENT '商品主图（Base64或URL）';

-- 修改 users 表的 avatar 字段类型
ALTER TABLE users MODIFY COLUMN avatar LONGTEXT COMMENT '用户头像（Base64或URL）';

-- 修改 banners 表的 image 字段类型
ALTER TABLE banners MODIFY COLUMN image LONGTEXT COMMENT '轮播图（Base64或URL）';

-- 修改 sellers 表的 logo 字段类型
ALTER TABLE sellers MODIFY COLUMN logo LONGTEXT COMMENT '商家Logo（Base64或URL）';
