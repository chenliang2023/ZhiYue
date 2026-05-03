// src/assets/fontCatalog.js

export const FONT_CATALOG = [
  // ===== 系统（跨平台默认）=====
  {
    id: 'system',
    name: '系统默认',
    category: '黑体',
    type: 'system',
    family: 'system-ui, -apple-system, "PingFang SC", "Microsoft YaHei", Arial, sans-serif',
  },

  // ===== 黑体（Sans）=====
  {
    id: 'heiti-mac',
    name: '苹方（mac）',
    category: '黑体',
    type: 'system',
    family: '"PingFang SC", "Helvetica Neue", Arial, sans-serif',
  },
  {
    id: 'heiti-win2',
    name: '黑体（win）',
    category: '黑体',
    type: 'system',
    family: '"SimHei", "Microsoft YaHei", sans-serif',
  },

  // ===== 宋体（Serif）=====
  {
    id: 'songti',
    name: '宋体',
    category: '宋体',
    type: 'system',
    family: '"SimSun", serif',
  },
  {
    id: 'songti-mac',
    name: '宋体（mac）',
    category: '宋体',
    type: 'system',
    family: '"Songti SC", "STSong", serif',
  },

  // ===== 楷体（Kai）=====
  {
    id: 'kaiti',
    name: '楷体',
    category: '楷体',
    type: 'system',
    family: '"KaiTi", serif',
  },

  {
    id: 'youranxiaokai',
    name: '悠然小楷',
    category: '楷体',
    type: 'css',
    family: 'Roboto, "slideyouran", sans-serif',
  },

  {
    id: 'xiawuwenkai',
    name: '霞鹜文楷',
    category: '楷体',
    type: 'css',
    family: 'Roboto, "LXGW WenKai GB Screen", sans-serif'
  },

  // ===== 其他系统（可选补充）=====
  {
    id: 'fangsong',
    name: '仿宋',
    category: '宋体',
    type: 'system',
    family: '"FangSong", "STFangsong", serif',
  },

  // ===== 手写 / 装饰（Google Fonts，通过 <link> 引入）=====
  {
    id: 'ma-shan-zheng',
    name: '马善政体',
    category: '手写',
    type: 'css',
    family: '"Ma Shan Zheng", cursive',
  },
  {
    id: 'zcool-xiaowei',
    name: '站酷小薇体',
    category: '手写',
    type: 'css',
    family: '"ZCOOL XiaoWei", sans-serif',
  },
  {
    id: 'long-cang',
    name: '龙藏体',
    category: '手写',
    type: 'css',
    family: '"Long Cang", cursive',
  },
  {
    id: 'liu-jian-mao-cao',
    name: '刘建毛草',
    category: '手写',
    type: 'css',
    family: '"Liu Jian Mao Cao", cursive',
  },
  {
    id: 'maokenzhuyuanti',
    name: '猫啃珠圆体',
    category: '手写',
    type: 'css',
    family : 'Roboto, "MaokenZhuyuanTi", sans-serif'
  }
]

// tabs 建议别写死，自动从 catalog 推导（避免以后增删字体要改两处）
export const FONT_CATEGORIES = ['全部', '系统', '黑体', '宋体', '楷体', '手写']
