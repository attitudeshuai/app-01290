# 前端管理后台 Dockerfile - 支持 ARM64 和 AMD64
# 阶段1: 构建阶段
FROM --platform=$BUILDPLATFORM node:18 AS builder

WORKDIR /app

# 复制 package.json 并安装依赖
COPY package*.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源代码并构建
COPY . .
RUN npm run build

# 阶段2: 运行阶段 - 使用支持多架构的 nginx
FROM nginx:1.25

LABEL maintainer="notebook-system"
LABEL description="课堂笔记管理系统管理后台前端"

# 删除默认配置
RUN rm -rf /usr/share/nginx/html/*

# 从构建阶段复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制 nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露端口
EXPOSE 80

# 启动 nginx
CMD ["nginx", "-g", "daemon off;"]
