# 招聘面试排期系统 - 前端

基于 Vue 3 + Element Plus 构建的招聘面试排期管理系统前端项目。

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vue Router** - 官方路由管理器
- **Pinia** - 状态管理库
- **Element Plus** - 基于 Vue 3 的组件库
- **ECharts** - 数据可视化图表库
- **Axios** - HTTP 客户端
- **Vite** - 前端构建工具

## 功能模块

### 1. 统计看板
- 关键数据统计卡片（候选人总数、面试总数、通过率、今日面试）
- 面试趋势折线图
- 岗位招聘情况环形图
- 面试官工作量柱状图
- 面试结果分布饼图

### 2. 候选人管理
- 候选人列表展示
- 新增/编辑候选人信息
- 候选人详情查看（包含面试记录）
- 按姓名、手机号、岗位筛选

### 3. 面试官管理
- 面试官列表展示
- 新增面试官信息
- 按姓名、部门筛选

### 4. 会议室管理
- 会议室列表展示
- 新增会议室信息
- 按名称、位置筛选

### 5. 岗位管理
- 岗位列表展示
- 新增岗位信息
- 面试阶段配置

### 6. 面试排期管理
- 排期列表展示
- 安排新面试
- 确认/取消面试
- 提交面试评价
- 查看面试评价

## 项目结构

```
frontend/
├── public/
├── src/
│   ├── api/                 # API 接口
│   │   ├── candidate.js
│   │   ├── interviewer.js
│   │   ├── meetingRoom.js
│   │   ├── position.js
│   │   ├── schedule.js
│   │   └── statistics.js
│   ├── components/          # 公共组件
│   ├── router/              # 路由配置
│   │   └── index.js
│   ├── views/               # 页面组件
│   │   ├── candidate/
│   │   │   ├── List.vue
│   │   │   ├── Form.vue
│   │   │   └── Detail.vue
│   │   ├── interviewer/
│   │   │   ├── List.vue
│   │   │   └── Form.vue
│   │   ├── meetingRoom/
│   │   │   ├── List.vue
│   │   │   └── Form.vue
│   │   ├── position/
│   │   │   ├── List.vue
│   │   │   ├── Form.vue
│   │   │   └── Stages.vue
│   │   ├── schedule/
│   │   │   ├── List.vue
│   │   │   └── Form.vue
│   │   └── Dashboard.vue
│   ├── utils/               # 工具函数
│   │   └── request.js      # Axios 封装
│   ├── App.vue
│   └── main.js
├── index.html
├── vite.config.js
├── package.json
└── README.md
```

## 快速开始

### 安装依赖

```bash
npm install
```

### 开发模式

```bash
npm run dev
```

项目将在 http://localhost:3001 启动

### 构建生产版本

```bash
npm run build
```

### 预览生产版本

```bash
npm run preview
```

## 端口配置

项目默认运行在 3001 端口，可在 `vite.config.js` 中修改：

```javascript
server: {
  port: 3001,
  proxy: {
    '/api': {
      target: 'http://localhost:3000',  // 后端服务地址
      changeOrigin: true
    }
  }
}
```

## API 接口

所有 API 接口统一封装在 `src/api/` 目录下，使用 `src/utils/request.js` 进行 HTTP 请求。接口包括：

- 候选人相关 API
- 面试官相关 API
- 会议室相关 API
- 岗位相关 API
- 面试排期相关 API
- 统计数据相关 API

## License

MIT
