<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部标题栏：左侧"沈阳云医院"城市名（带下拉箭头，仅展示），右侧消息信封图标，纯静态展示区 -->
    <header>
      <div class="header-content">
        <div class="header-content-left">
          <h1>沈阳云医院</h1>
          <i class="fa fa-angle-down"></i>
        </div>
        <i class="fa fa-envelope-o"></i>
      </div>
      <div class="header-bottom"></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 功能菜单导航区：左边大 logo 图，右边 2 列 3 行的宫格菜单，
         每一项由 v-for 遍历 data.menus 渲染（图标+标题+副标题），点击触发 onMenu 跳转 -->
    <nav>
      <div class="logo-img">
        <img :src="img('yuyue.png')" alt="" />
      </div>
      <ul>
        <li v-for="menu in menus" :key="menu.name" @click="onMenu(menu)">
          <img :src="menu.icon" alt="" />
          <div class="nav-item-text">
            <h3>{{ menu.name }}</h3>
            <p>{{ menu.sub }}</p>
          </div>
        </li>
      </ul>
    </nav>

    <!-- 我的健康报告模块：点击"立即查看"跳转到报告列表页 /reportList -->
    <div class="report">
      <div class="item-title"><p>我的健康报告</p></div>
      <div class="report-content">
        <span>随时随地查看您的体检报告</span>
        <div @click="$router.push('/reportList')">立即查看</div>
      </div>
    </div>

    <!-- 推荐医生模块：横向排布的医生头像卡片，v-for 遍历 data.doctors 渲染，
         目前是静态展示数据，点击弹"暂未开放"提示 -->
    <div class="doctor">
      <div class="item-title"><p>推荐医生</p></div>
      <ul>
        <li v-for="doctor in doctors" :key="doctor.name" @click="notOpen">
          <img :src="doctor.icon" alt="" />
          <h3>{{ doctor.name }}</h3>
          <p>{{ doctor.title }}</p>
        </li>
      </ul>
    </div>

    <!-- 健康评估模块：6 张评估图（assess1~6.png）横向滚动展示，
         ref="scrollBox" 是可视窗口容器、ref="scrollBar" 是整体可拖动的滑动条，
         mounted 里调用 initScroll 实现触摸/鼠标拖拽滑动 -->
    <div class="assess">
      <div class="item-title"><p>健康评估</p></div>
      <div class="assess-content">
        <div class="scroll-box" ref="scrollBox">
          <ul ref="scrollBar">
            <li v-for="n in 6" :key="n">
              <img :src="img('assess' + n + '.png')" alt="" />
            </li>
          </ul>
        </div>
      </div>
    </div>

    <!-- 健康资讯模块：图文资讯列表，v-for 遍历 data.newsList 渲染（缩略图+标题+日期+浏览量） -->
    <div class="info">
      <div class="item-title"><p>健康资讯</p></div>
      <ul>
        <li v-for="news in newsList" :key="news.title">
          <img :src="news.icon" alt="" />
          <div>
            <h3>{{ news.title }}</h3>
            <span>{{ news.date }}</span>
            <p><i class="fa fa-eye"></i>{{ news.views }}人浏览</p>
          </div>
        </li>
      </ul>
    </div>

    <!-- 底部占位条：防止内容被固定定位的 footer 遮挡 -->
    <div class="bottom-ban"></div>
    <!-- 底部 tab 导航栏（4 个入口）：云医院=首页 /index；商城、发现暂未开放；我=个人中心 /personal -->
    <footer>
      <ul>
        <li @click="$router.push('/index')">
          <i class="fa fa-home"></i>
          <p>云医院</p>
        </li>
        <li @click="notOpen">
          <i class="fa fa-opencart"></i>
          <p>商城</p>
        </li>
        <li @click="notOpen">
          <i class="fa fa-compass"></i>
          <p>发现</p>
        </li>
        <li @click="$router.push('/personal')">
          <i class="fa fa-user"></i>
          <p>我</p>
        </li>
      </ul>
    </footer>
  </div>
</template>

<script>
// 导入统一的 axios 请求实例（本页面虽暂未直接调后端接口，保留引入以便扩展）
import request from '../common'
// 导入轻量 toast 提示工具
import { toast } from '../utils/toast'

export default {
  // 组件名：Index 首页（登录成功后的主页面，路由 /index，含宫格菜单、报告、医生、评估、资讯等板块）
  name: 'Index',
  data() {
    return {
      // menus：首页宫格菜单数据数组，每项 { name 菜单名, sub 副标题, icon 图标, to 跳转路由 }；
      // icon 用 require() 把图片路径交给 webpack 处理；
      // to 为空字符串的菜单（预约挂号/健康商城/健康评估/健康资讯）点击时提示"暂未开放"，
      // 只有"体检预约"（跳 /appointment）和"体检报告"（跳 /reportList）真正可用
      menus: [
        { name: '体检预约', sub: '在线预约体检', icon: require('@/assets/prj/img/menu01.png'), to: '/appointment' },
        { name: '体检报告', sub: '查询体检报告', icon: require('@/assets/prj/img/menu02.png'), to: '/reportList' },
        { name: '预约挂号', sub: '医院预约挂号', icon: require('@/assets/prj/img/menu03.png'), to: '' },
        { name: '健康商城', sub: '健康优质好物', icon: require('@/assets/prj/img/menu04.png'), to: '' },
        { name: '健康评估', sub: '评估健康状况', icon: require('@/assets/prj/img/menu05.png'), to: '' },
        { name: '健康资讯', sub: '热点健康资讯', icon: require('@/assets/prj/img/menu06.png'), to: '' }
      ],
      // doctors：推荐医生静态展示数组（8 位医生：姓名+职称+头像），课程项目写死，不调后端
      doctors: [
        { name: '刘长胜', title: '主任医师', icon: require('@/assets/prj/img/doctor1.jpg') },
        { name: '孙晶', title: '副主任医师', icon: require('@/assets/prj/img/doctor2.jpg') },
        { name: '吕红边', title: '主任医师', icon: require('@/assets/prj/img/doctor3.jpg') },
        { name: '李君荧', title: '主治医师', icon: require('@/assets/prj/img/doctor4.jpg') },
        { name: '张石凡', title: '副主任医师', icon: require('@/assets/prj/img/doctor5.jpg') },
        { name: '赵桂凤', title: '主任医师', icon: require('@/assets/prj/img/doctor6.jpg') },
        { name: '李文', title: '主治医师', icon: require('@/assets/prj/img/doctor7.jpg') },
        { name: '吴晓梦', title: '副主任医师', icon: require('@/assets/prj/img/doctor8.jpg') }
      ],
      // newsList：健康资讯静态展示数组（2 条资讯：配图+标题+发布日期+浏览人数）
      newsList: [
        { icon: require('@/assets/prj/img/info1.png'), title: '查出来肺结节，是不是要得肺炎了？', date: '2026-10-20', views: 4312 },
        { icon: require('@/assets/prj/img/info2.png'), title: '体检查出甲状腺结节，怎么办？', date: '2026-10-18', views: 3699 }
      ]
    }
  },
  // mounted：组件挂载完成后执行的钩子
  // 1. 登录态校验：sessionStorage('users') 里没有用户信息说明未登录，toast 提示并强制跳回 /login；
  // 2. 校验通过后调用 this.initScroll() 初始化"健康评估"横向拖动滑动条
  mounted() {
    // 登录态校验：sessionStorage('users') 取不到值说明未登录
    if (!sessionStorage.getItem('users')) {
      // toast 提示用户先去登录
      toast('请先登录')
      // 强制跳回登录页 /login
      this.$router.push('/login')
      // return 中断 mounted，不再往下初始化滑动条
      return
    }
    // 已登录：调用 initScroll 初始化"健康评估"横向拖动滑动条
    this.initScroll()
  },
  methods: {
    // img：图片路径辅助方法，把图片文件名拼成完整路径交给 webpack 打包，
    // 用在 :src="img('yuyue.png')" 这种动态图片绑定里（require 参数必须是字符串字面量拼接）
    img(name) {
      // 字符串拼接完整图片路径后 require，交给 webpack 打包出真实资源地址
      return require('@/assets/prj/img/' + name)
    },
    // onMenu：宫格菜单点击处理。menu.to 有值就跳对应路由（体检预约/体检报告），
    // 否则调用 notOpen 提示功能未开放
    onMenu(menu) {
      // menu.to 有值说明是真功能（体检预约/体检报告），跳转到对应路由
      if (menu.to) {
        this.$router.push(menu.to)
      } else {
        // to 为空串说明是占位菜单，调用 notOpen 弹"暂未开放"提示
        this.notOpen()
      }
    },
    // notOpen：占位功能的统一提示（商城、发现、医生等未实现模块点它）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    },
    // 健康评估横向滑动条（触摸 + 鼠标拖动）
    // initScroll：给 .scroll-box 注册触摸和鼠标事件，实现用手指/鼠标把 assess 图片列表左右拖动：
    // 1. stop 计算可拖动的极限位置 = 容器宽度 - 滑动条总宽度（负值，即最左能拖到多远）；
    // 2. move(x) 根据当前手指位置 x 计算新偏移 = 本次位移 + 上次位置 barLeft，
    //    并限制在 [stop, 0] 区间内（拖不出去），最后改 bar.style.left 生效；
    // 3. 手机端监听 touchstart/touchmove/touchend，电脑端监听 mousedown/mousemove/mouseup，
    //    拖动标志 dragging 用来区分"按住了在拖"还是"松开了"。
    // 注意：这是纯前端交互，不涉及后端接口
    initScroll() {
      // 通过 ref 拿到可视窗口容器 DOM（模板里 ref="scrollBox" 的 div）
      const box = this.$refs.scrollBox
      // 通过 ref 拿到整体滑动条 DOM（模板里 ref="scrollBar" 的 ul）
      const bar = this.$refs.scrollBar
      // 兜底判断：两个元素只要有一个没渲染出来就直接返回，避免下面空指针报错
      if (!box || !bar) {
        return
      }
      // 滚动条向左滚动的极限位置（滚动条容器宽度-滚动条长度，负值=最左能拖到多远）
      const stop = box.offsetWidth - bar.offsetWidth
      // startX：记录本次按下时手指/鼠标的横坐标
      let startX = 0
      // barLeft：记录按下瞬间滑动条当前的 left 偏移（拖动起点）
      let barLeft = 0
      // dragging：拖动标志位，true=按住拖动中，false=已松开
      let dragging = false
      // move(x)：核心拖动函数，x 是当前手指/鼠标的横坐标
      const move = (x) => {
        // 新偏移 = 本次位移(当前x-起点x) + 按下时的原偏移 barLeft
        let len = x - startX + barLeft
        // 右边界保护：len 大于 0 说明往右拖过头了，强制回到 0（初始位置）
        if (len >= 0) {
          len = 0
        }
        // 左边界保护：len 小于 stop 说明往左拖过头了，强制回到极限位置 stop
        if (len <= stop) {
          len = stop
        }
        // 把限制后的偏移写回滑动条的 left 样式，页面随之滑动
        bar.style.left = len + 'px'
      }
      // 手机端：手指按下——置拖动标志为 true，并记录起点横坐标和滑动条原偏移
      box.addEventListener('touchstart', (e) => {
        dragging = true
        startX = e.targetTouches[0].pageX
        barLeft = bar.offsetLeft
      })
      // 手机端：手指移动——只有拖动标志为 true 时才调用 move 更新偏移
      box.addEventListener('touchmove', (e) => {
        if (dragging) {
          move(e.targetTouches[0].pageX)
        }
      })
      // 手机端：手指抬起——拖动结束，标志位置 false
      box.addEventListener('touchend', () => {
        dragging = false
      })
      // 电脑端：鼠标按下——逻辑同 touchstart
      box.addEventListener('mousedown', (e) => {
        dragging = true
        startX = e.pageX
        barLeft = bar.offsetLeft
      })
      // 电脑端：鼠标移动——监听在 window 上（鼠标可能移出容器），拖动中才更新
      window.addEventListener('mousemove', (e) => {
        if (dragging) {
          move(e.pageX)
        }
      })
      // 电脑端：鼠标抬起——拖动结束，标志位置 false
      window.addEventListener('mouseup', () => {
        dragging = false
      })
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 index.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/index.css");
</style>
