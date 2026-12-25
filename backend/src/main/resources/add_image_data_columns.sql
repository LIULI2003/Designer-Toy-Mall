-- 添加图片数据存储字段（Base64格式）
-- 存储图片的Base64编码数据，不存储文件路径

-- 用户表添加头像数据字段
ALTER TABLE users ADD COLUMN avatar_data LONGTEXT COMMENT '头像图片Base64数据';

-- 商品表添加图片数据字段
ALTER TABLE products ADD COLUMN image_data LONGTEXT COMMENT '商品主图Base64数据';
ALTER TABLE products ADD COLUMN images_data LONGTEXT COMMENT '商品多图Base64数据（JSON数组）';

-- 轮播图表添加图片数据字段
ALTER TABLE banners ADD COLUMN image_data LONGTEXT COMMENT '轮播图Base64数据';

-- 商家表添加Logo数据字段
ALTER TABLE sellers ADD COLUMN logo_data LONGTEXT COMMENT '商家Logo Base64数据';

-- 商品评论表添加评论图片数据字段
ALTER TABLE product_reviews ADD COLUMN images_data LONGTEXT COMMENT '评论图片Base64数据（JSON数组）';

-- 售后表添加图片数据字段
ALTER TABLE after_sales ADD COLUMN images_data LONGTEXT COMMENT '售后申请图片Base64数据（JSON数组）';
