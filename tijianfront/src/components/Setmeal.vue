<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回医院列表页），中间标题"选择体检套餐"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>选择体检套餐</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 体检套餐列表：v-for 遍历 data.setmealList 渲染，key 用套餐主键 smId；
         每一项上半部分是套餐名+价格（点击进入选日期），右侧"明细"按钮点击展开/收起套餐详情表 -->
    <ul class="setmeal">
      <li v-for="setmeal in setmealList" :key="setmeal.smId">
        <div class="item">
          <!-- 套餐左侧：名称+价格，点击调用 toSelectDate 跳选择日期页 -->
          <div class="item-left" @click="toSelectDate(setmeal)">
            <h3>{{ setmeal.name }}</h3>
            <p>￥{{ setmeal.price }}</p>
          </div>
          <!-- 套餐右侧："明细"开关，点击调用 toggle 切换该套餐的详情展开状态 -->
          <div class="item-right" @click="toggle(setmeal.smId)">
            <p>明细</p>
            <i class="fa fa-angle-down"></i>
          </div>
        </div>
        <!-- 套餐明细表格：v-show 控制只有被点中的套餐（openId === smId）才显示，
             含套餐名称/价格/适用人群/说明；适用人群按业务约定 type 判断：1=男性，0=女性 -->
        <div class="item-content" v-show="openId === setmeal.smId">
          <table>
            <tr>
              <th colspan="2">套餐明细</th>
            </tr>
            <tr>
              <td>套餐名称</td>
              <td>{{ setmeal.name }}</td>
            </tr>
            <tr>
              <td>套餐价格</td>
              <td>￥{{ setmeal.price }}</td>
            </tr>
            <tr>
              <td>适用人群</td>
              <td>{{ setmeal.type === 1 ? '男性' : '女性' }}</td>
            </tr>
            <tr>
              <td>套餐说明</td>
              <td>包含一般检查、血常规、尿常规、肝功、肾功、血脂、血糖、心电图、腹部彩超等检查项目</td>
            </tr>
          </table>
        </div>
      </li>
    </ul>
    <!-- 空状态提示：套餐列表为空时显示"暂无体检套餐" -->
    <div class="empty" v-if="setmealList.length === 0">暂无体检套餐</div>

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
  // 组件名：Setmeal 体检套餐列表页（路由 /setmeal），
  // 是预约流程第 3 步：从医院页带 hpId/mode 参数进来，选好套餐后跳选择日期页
  name: 'Setmeal',
  data() {
    return {
      // hpId：医院 id，从上一页 Hospital 的路由参数 this.$route.query.hpId 取得，
      // 选套餐时原样带给下一页（确认订单时要用）
      hpId: this.$route.query.hpId,
      // mode：预约方式（0=本人 1=家属），从上一页路由参数取得，缺省按 0（本人），
      // 继续向选择日期页传递
      mode: this.$route.query.mode || 0,
      // setmealList：套餐列表数据，mounted 时调用后端接口填充，初始为空数组
      setmealList: [],
      // openId：当前展开"明细"的套餐 id（0 表示全部收起），
      // 模板里用 v-show="openId === setmeal.smId" 控制明细表格显示
      openId: 0
    }
  },
  // mounted：组件挂载完成后自动调后端接口拉取套餐数据
  // 业务逻辑：用 Promise.all 并发调用两次 POST /setmeal/listSetmealByType，
  // 参数 { type: 1 } 查男士套餐、{ type: 0 } 查女士套餐（套餐 type 约定：1=男 0=女），
  // 两个请求都返回后用扩展运算符把两个数组合并成一个 setmealList，
  // 这样页面会同时展示男/女两类套餐供用户挑选
  mounted() {
    // 并发查询男士/女士两类套餐后合并
    // Promise.all 接收请求 1：POST /setmeal/listSetmealByType 参数 { type: 1 }（1=男士套餐）
    Promise.all([
      request.post('/setmeal/listSetmealByType', { type: 1 }),
      // 请求 2：同一接口参数 { type: 0 }（0=女士套餐），两个请求同时发出
      request.post('/setmeal/listSetmealByType', { type: 0 })
    ]).then(([r1, r2]) => {
      // 两个请求都回来后：r1.data 男士套餐数组 + r2.data 女士套餐数组，
      // 各自 || [] 兜底防空，再用扩展运算符合并成一个完整列表
      this.setmealList = [...(r1.data || []), ...(r2.data || [])]
    })
  },
  methods: {
    // 点击展开/收起套餐明细（替代评审 setmeal.js 的 display 切换）
    // toggle：切换某套餐明细的展开状态——
    // 如果当前 openId 已是该套餐（说明已展开）就把它置 0（收起），
    // 否则置为该套餐 smId（展开）；同时只允许展开一个套餐的明细
    toggle(smId) {
      // 三元表达式：openId 已是该套餐说明处于展开状态 → 置 0 收起；否则置为 smId 展开
      this.openId = this.openId === smId ? 0 : smId
    },
    // toSelectDate：选定套餐后进入预约流程下一步
    // 跳转到选择日期页 /selectDate，query 带三个参数：
    //   hpId —— 医院 id（本页从上页接到的，继续传递）；
    //   smId —— 该套餐的 id；
    //   mode —— 预约方式（0=本人 1=家属），继续传递
    toSelectDate(setmeal) {
      // 编程式导航跳选择日期页 /selectDate，query 携带 hpId（医院 id）、
      // smId（本套餐 id）、mode（预约方式），三个参数一路传到确认订单页
      this.$router.push({
        path: '/selectDate',
        query: { hpId: this.hpId, smId: setmeal.smId, mode: this.mode }
      })
    },
    // notOpen：占位功能的统一提示（底部"商城""发现"暂未开放）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 setmeal.css；font-awesome 与 reset.css 已在 main.js 全局引入；
     下面 .empty 是在评审框架基础上新增的"暂无数据"提示样式 -->
<style scoped>
    @import url("../assets/prj/css/setmeal.css");

    .empty {
        width: 100%;
        text-align: center;
        color: #999;
        font-size: 4vw;
        padding: 10vw 0;
    }
</style>
