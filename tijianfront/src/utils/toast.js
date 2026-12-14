// ============================================================
// utils/toast.js —— 全局轻量"吐司"提示工具（纯原生 JS 实现，无第三方 UI 依赖）
// 用法：import { toast } from '../utils/toast'
//       toast('登录成功')                     // 默认显示 2 秒
//       toast('加载中...', 3000)              // 自定义显示 3 秒
// 为什么自己写：项目没有引入 vant/element 等组件库，
//               用一个固定定位的小黑框提示用户操作结果，样式内联不依赖任何全局 css
// ============================================================

/**
 * 弹出一条全局提示
 * @param {string} msg      要显示的提示文字
 * @param {number} duration 提示停留时长（毫秒），默认 2000 即 2 秒后自动消失
 */
export function toast(msg, duration = 2000) {
  // 第 1 步：如果页面上已经有一条 toast（通过 className 查找），先把它移除
  //         避免连续调用时旧提示还挂着、两条叠在一起
  const old = document.querySelector('.global-toast')
  if (old) {
    old.remove()
  }
  // 第 2 步：动态创建一个 div 元素作为提示框
  const el = document.createElement('div')
  // 设置 className 为 'global-toast'，既作为样式标识，也方便下次查找移除
  el.className = 'global-toast'
  // 用 textContent 写入提示文字（比 innerHTML 安全，不会被当 HTML 解析）
  el.textContent = msg
  // 第 3 步：通过 cssText 内联设置样式（不走 css 文件，复制即用）：
  //  - fixed 定位 + left/top 50% + translate(-50%,-50%)：水平垂直都居中
  //  - 黑色半透明背景(rgba 0,0,0,0.75) + 白字：典型的移动端提示样式
  //  - 圆角 8px、内边距 10px 18px：让提示块更好看
  //  - z-index:9999：保证盖在所有页面内容之上
  //  - max-width:70% + 自动换行：文字太长时不会超出屏幕
  el.style.cssText =
    'position:fixed;left:50%;top:50%;transform:translate(-50%,-50%);' +
    'background:rgba(0,0,0,0.75);color:#fff;font-size:14px;line-height:1.5;' +
    'padding:10px 18px;border-radius:8px;z-index:9999;max-width:70%;' +
    'text-align:center;word-break:break-all;'
  // 第 4 步：把提示框挂到 body 上（脱离组件层级，任何页面调用都在最顶层显示）
  document.body.appendChild(el)
  // 第 5 步：定时器到点后自动移除该元素，实现"N 秒后自动消失"
  setTimeout(() => {
    el.remove()
  }, duration)
}
