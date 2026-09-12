# 阶段二：部署到 Nginx
FROM nginx:1.28.3-alpine

# 复制构建产物到 Nginx 的默认静态文件目录
COPY dist /usr/local/nginx/html/rental-house

# 暴露 Nginx 默认端口 80
EXPOSE 80

# Nginx 默认启动命令，无需额外配置
COPY nginx.conf /etc/nginx/nginx.conf
