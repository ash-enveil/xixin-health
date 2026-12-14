<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回上一页），中间标题"健康报告"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>健康报告</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 报告列表区（页面主体）：顶部 banner 图，下面是已完成体检订单的报告列表 -->
    <section>
      <!-- 报告模块 banner 配图 -->
      <img :src="img('report.png')" alt="" />
      <!-- 报告列表：v-for 遍历 data.orderList 渲染，key 用订单主键 orderId；
           每项左侧：文件图标 + 套餐名（后端联表返回 order.setmeal.name，取不到则显示"体检报告"）
                     + 体检日期（formatDate 转成"x年x月x日"）；
           右侧：右箭头示意可点击，点击整项触发 toReport 进入报告详情 -->
      <ul>
        <li v-for="order in orderList" :key="order.orderId" @click="toReport(order)">
          <div class="left">
            <i class="fa fa-file-text-o"></i>
            <div>
              <p>{{ order.setmeal ? order.setmeal.name : '体检报告' }}</p>
              <p>{{ formatDate(order.orderDate) }}</p>
            </div>
          </div>
          <div class="right">
            <i class="fa fa-angle-right"></i>
          </div>
        </li>
      </ul>
      <!-- 空状态提示：没有任何已完成体检时显示"暂无体检报告" -->
      <div class="empty" v-if="orderList.length === 0">暂无体检报告</div>
    </section>

    <!-- 底部占位条：防止内容被固定定位的 footer 遮挡 -->
    <div class="bottom-ban"></div>
    <!-- 底部 tab 导航栏：云医院=首页 /index；商城、发现暂未开放；我=个人中心 /personal -->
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
// 导入统一的 axios 请求实例（baseURL 指向后端 http://localhost:8080）
import request from '../common'
// 导入轻量 toast 提示工具
import { toast } from '../utils/toast'

export default {
  // 组件名：ReportList 健康报告列表页（路由 /reportList），
  // 展示当前登录用户"已完成"体检的订单（一份完成订单对应一份报告），点击进入报告详情
  name: 'ReportList',
  data() {
    return {
      // user：当前登录用户对象——从 sessionStorage('users') 读出登录时存的 JSON 并 parse，
      // '|| {}' 兜底防止未登录时 JSON.parse 报错；主要用其 userId 字段查询已完成订单
      user: JSON.parse(sessionStorage.getItem('users') || '{}'),
      // orderList：已完成体检的订单列表，mounted 时调后端接口填充，初始为空数组；
      // 每个订单对象含 orderId、orderDate（体检日期）、setmeal（联表查出的套餐对象）
      orderList: []
    }
  },
  // mounted：组件挂载完成后自动查"已完成"订单
  // 调用接口 POST /orders/listOrdersByUserId，
  // 参数 { userId 登录用户手机号, state: 2 } ——
  // state 是订单状态约定：1=待体检，2=已完成；报告只对已完成体检（state=2）的订单展示
  mounted() {
    // 调后端接口 POST /orders/listOrdersByUserId 查"已完成"订单：
    // 参数 userId（登录用户手机号）+ state: 2（2=已完成；报告只对完成体检的订单展示）
    request
      .post('/orders/listOrdersByUserId', { userId: this.user.userId, state: 2 })
      .then((res) => {
        // 把返回的订单数组赋给 orderList，页面列表随响应式自动渲染
        this.orderList = res.data
      })
  },
  methods: {
    // img：图片路径辅助方法，把图片文件名拼成完整路径交给 webpack 打包（用于动态 :src 绑定）
    img(name) {
      // 字符串拼接完整图片路径后 require，交给 webpack 打包出真实资源地址
      return require('@/assets/prj/img/' + name)
    },
    // formatDate：日期格式化——把订单里的 "yyyy-MM-dd" 转成 "yyyy年M月d日" 展示，
    // parseInt 去掉月/日前导零（如 03 -> 3）；date 为空返回空串兜底
    formatDate(date) {
      // 入参为空直接返回空串，避免模板渲染报错
      if (!date) {
        return ''
      }
      // 按 "-" 切成 [年, 月, 日] 三段
      const arr = String(date).split('-')
      // 拼成"X年X月X日"；parseInt 去掉月/日的前导零（03 -> 3）
      return `${arr[0]}年${parseInt(arr[1])}月${parseInt(arr[2])}日`
    },
    // toReport：点击某条报告进入详情页
    // 跳转到 /report，query 带 orderId（订单号），报告详情页据此查询该订单的全部报告明细
    toReport(order) {
      // 编程式导航跳报告详情页 /report，query 带上该订单的 orderId，
      // 详情页据此调用三个接口查询该次体检的报告明细与结论
      this.$router.push({ path: '/report', query: { orderId: order.orderId } })
    },
    // notOpen：占位功能的统一提示（底部"商城""发现"暂未开放）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 reportlist.css；font-awesome 与 reset.css 已在 main.js 全局引入；
     下面 .empty 是在评审框架基础上新增的"暂无数据"提示样式 -->
<style scoped>
    @import url("../assets/prj/css/reportlist.css");

    .empty {
        width: 100%;
        text-align: center;
        color: #999;
        font-size: 4vw;
        padding: 10vw 0;
    }
</style>
