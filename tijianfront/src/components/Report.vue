<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回报告列表页），
         中间标题用计算属性 reportTitle（"x年x月x日体检报告"），右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>{{ reportTitle }}</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 页签切换栏：两个 tab——"报告详情"（activeTab=0）和"总检结论"（activeTab=1），
         点击切换 activeTab，被选中的 tab 加 active 高亮样式 -->
    <nav>
      <div :class="{ active: activeTab === 0 }" @click="activeTab = 0">报告详情</div>
      <div :class="{ active: activeTab === 1 }" @click="activeTab = 1">总检结论</div>
    </nav>

    <!-- 报告详情 tab（activeTab=0 时显示）：
         外层 v-for 遍历 ciReportList（按检查科室/项目分组，如血常规），
         内层 v-for 遍历每组的 ciDetailedReportList（该组下每一条检查项明细） -->
    <div class="nav-content-item" v-show="activeTab === 0">
      <div class="item" v-for="ciReport in ciReportList" :key="ciReport.cirId">
        <!-- 分组标题：检查项目/科室名称 -->
        <div class="title">{{ ciReport.ciName }}</div>
        <ul>
          <li v-for="detail in ciReport.ciDetailedReportList" :key="detail.cidrId">
            <!-- 数值型检查项（type !== 4）：左边项目名+异常标记，右边测量值+单位+参考范围 -->
            <div class="indications" v-if="detail.type !== 4">
              <div class="left">
                <!-- isError=1 表示该项结果异常，显示红色"异常"角标（业务约定） -->
                <div v-if="detail.isError === 1">异常</div>
                <p>{{ detail.name }}</p>
              </div>
              <div class="right">
                <p>{{ detail.value }} {{ detail.unit }}</p>
                <p>参考范围：{{ normalRange(detail) }}</p>
              </div>
            </div>
            <!-- 描述型检查项（type === 4，如心电图/彩超这类无法量化的项目）：
                 只显示项目名 + 描述文字（优先取 value，没有则取 normalValueString） -->
            <div class="indications-type-4" v-else>
              <div>{{ detail.name }}</div>
              <div>{{ detail.value || detail.normalValueString }}</div>
            </div>
          </li>
        </ul>
      </div>
      <!-- 空状态：报告明细接口没查到数据时显示"暂无报告明细" -->
      <div class="item" v-if="ciReportList.length === 0">
        <div class="title">报告详情</div>
        <ul>
          <li class="conclusion-title">暂无报告明细</li>
        </ul>
      </div>
    </div>

    <!-- 总检结论 tab（activeTab=1 时显示）：
         有结论数据时逐条渲染（标题+内容），否则提示"体检报告尚未归档" -->
    <div class="nav-content-item" v-show="activeTab === 1">
      <div class="item" v-if="overallList.length > 0">
        <div class="title">总检结论</div>
        <ul>
          <li class="conclusion-content" v-for="(item, index) in overallList" :key="index">
            <h3>{{ item.title }}</h3>
            <p>{{ item.content }}</p>
          </li>
        </ul>
      </div>
      <div class="item" v-else>
        <div class="title">总检结论</div>
        <ul>
          <li class="conclusion-title">体检报告尚未归档</li>
        </ul>
      </div>
    </div>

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
  // 组件名：Report 体检报告详情页（路由 /report），
  // 按订单号展示该次体检的分组报告明细 + 总检结论，数据全部来自订单 id 关联查询
  name: 'Report',
  data() {
    return {
      // orderId：订单号，从报告列表页路由参数 this.$route.query.orderId 取得，
      // mounted 里三个接口都靠它查询对应数据
      orderId: this.$route.query.orderId,
      // activeTab：当前页签索引，0=报告详情（默认），1=总检结论；控制两个 tab 的显隐和高亮
      activeTab: 0,
      // orderDate：该订单的体检日期（yyyy-MM-dd），来自接口 /orders/getOrdersById，
      // 用于计算属性 reportTitle 拼出页面标题
      orderDate: '',
      // ciReportList：分组报告明细列表，来自接口 /ciReport/listCiReport；
      // 每个元素是一组检查项目：cirId、ciName（项目名）、
      // ciDetailedReportList（明细数组，每条含 name/value/unit/isError/type/minRange/maxRange/normalValueString）
      ciReportList: [],
      // overallList：总检结论列表，来自接口 /overallResult/listOverallResultByOrderId，
      // 每条含 title（结论标题）和 content（结论内容）；为空表示报告尚未归档
      overallList: []
    }
  },
  // computed：计算属性区
  computed: {
    // reportTitle：页面顶部标题——orderDate 有值时拼成"x年x月x日体检报告"，
    // 无值时兜底显示"体检报告"；依赖 orderDate 变化自动重新计算
    reportTitle() {
      // orderDate 还没查回来（空串）时兜底显示"体检报告"
      if (!this.orderDate) {
        return '体检报告'
      }
      // 按 "-" 切成 [年, 月, 日] 三段
      const arr = String(this.orderDate).split('-')
      // 拼成"X年X月X日体检报告"；parseInt 去掉月/日前导零（03 -> 3）
      return `${arr[0]}年${parseInt(arr[1])}月${parseInt(arr[2])}日体检报告`
    }
  },
  // mounted：组件挂载完成后并发请求三个接口（都传 orderId）：
  // 1. POST /orders/getOrdersById → 拿订单的 orderDate 用于标题；
  // 2. POST /ciReport/listCiReport → 分组报告明细列表；
  // 3. POST /overallResult/listOverallResultByOrderId → 总检结论列表；
  // '|| []' 兜底：接口返回空时也保持数组类型，避免模板 v-for/length 报错
  mounted() {
    // 请求 1：POST /orders/getOrdersById，参数 { orderId } 查订单信息
    request.post('/orders/getOrdersById', { orderId: this.orderId }).then((res) => {
      // 取订单的 orderDate 存入 data，供计算属性 reportTitle 拼标题；订单不存在时兜底空串
      this.orderDate = res.data ? res.data.orderDate : ''
    })
    // 请求 2：POST /ciReport/listCiReport，参数 { orderId } 查分组报告明细
    request.post('/ciReport/listCiReport', { orderId: this.orderId }).then((res) => {
      // '|| []' 兜底：接口返回空也保持数组类型，避免模板 v-for/length 报错
      this.ciReportList = res.data || []
    })
    // 请求 3：POST /overallResult/listOverallResultByOrderId，参数 { orderId } 查总检结论
    request.post('/overallResult/listOverallResultByOrderId', { orderId: this.orderId }).then((res) => {
      // 结论数组存入 overallList（为空时模板显示"体检报告尚未归档"）
      this.overallList = res.data || []
    })
  },
  methods: {
    // normalRange：拼装某条明细的"参考范围"展示文字——
    // 优先用后端给好的文字描述 normalValueString（如"阴性"）；
    // 否则拼数值区间 "minRange~maxRange 单位"（如"3.5~5.5 mmol/L"）
    normalRange(detail) {
      // 优先用后端给好的文字描述 normalValueString（如"阴性"，描述型结果没有数值区间）
      if (detail.normalValueString) {
        return detail.normalValueString
      }
      // 没有文字描述就拼数值区间"minRange~maxRange 单位"（如"3.5~5.5 mmol/L"）
      return `${detail.minRange}~${detail.maxRange} ${detail.unit || ''}`
    },
    // notOpen：占位功能的统一提示（底部"商城""发现"暂未开放）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 report.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/report.css");
</style>
