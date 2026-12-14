<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回选择日期页），中间标题"确认订单"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>确认订单</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 订单信息确认表（页面主体）：逐行展示体检人、证件、手机号、医院、套餐、日期等，
         数据来源三部分：sessionStorage('users') 的登录用户、路由参数、
         mounted 里调后端接口查到的 hospital/setmeal 对象 -->
    <section>
      <div class="title"><p>订单信息</p></div>
      <table>
        <tr>
          <!-- 体检人：家属预约（mode=1）时显示输入框手动填家属姓名；
               本人预约（mode=0）时直接展示登录用户真实姓名（只读） -->
          <td>体检人</td>
          <td>
            <input
              v-if="mode === 1"
              type="text"
              v-model="familyName"
              placeholder="请输入家属姓名"
            />
            <template v-else>{{ user.realName }}</template>
          </td>
        </tr>
        <tr>
          <!-- 证件号码：登录用户身份证号（注册时填写，存于 sessionStorage('users')） -->
          <td>证件号码</td>
          <td>{{ user.identityCard }}</td>
        </tr>
        <tr>
          <!-- 手机号码：登录账号即用户手机号 -->
          <td>手机号码</td>
          <td>{{ user.userId }}</td>
        </tr>
        <tr>
          <!-- 体检医院：来自接口 /hospital/getHospitalById 返回的医院对象名称 -->
          <td>体检医院</td>
          <td>{{ hospital ? hospital.name : '' }}</td>
        </tr>
        <tr>
          <!-- 体检套餐：来自接口 /setmeal/getSetmealById 返回的套餐对象名称 -->
          <td>体检套餐</td>
          <td>{{ setmeal ? setmeal.name : '' }}</td>
        </tr>
        <tr>
          <!-- 体检日期：路由参数 date（yyyy-MM-dd），经 fmtDate 转成"x年x月x日"展示 -->
          <td>体检日期</td>
          <td>{{ fmtDate(date) }}</td>
        </tr>
        <tr>
          <!-- 营业时间：医院对象字段 -->
          <td>营业时间</td>
          <td>{{ hospital ? hospital.businessHours : '' }}</td>
        </tr>
        <tr>
          <!-- 采集截止：医院对象字段（当天最晚可采样的时间） -->
          <td>采集截止</td>
          <td>{{ hospital ? hospital.deadline : '' }}</td>
        </tr>
      </table>
    </section>

    <!-- 底部结算条：左侧显示总价（套餐价格 setmeal.price），右侧"提交订单"按钮调用 pay -->
    <div class="bottom-btn">
      <div class="first">
        总价：<span>￥{{ setmeal ? setmeal.price : '' }}</span>
      </div>
      <div class="last" @click="pay">提交订单</div>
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
  // 组件名：ConfirmOrder 确认订单页（路由 /confirmOrder），
  // 是预约流程最后一步：核对订单信息后提交订单（写入 orders 表）
  name: 'ConfirmOrder',
  data() {
    return {
      // user：当前登录用户对象——从 sessionStorage('users') 读出登录时存的 JSON 并 parse；
      // '|| {}' 兜底：万一没登录拿到空对象，避免 JSON.parse 报错。
      // 这里用到 realName（本人预约时显示）、userId（查订单/下单）、identityCard（展示）
      user: JSON.parse(sessionStorage.getItem('users') || '{}'),
      // hpId：医院 id，来自路由参数（选择日期页一路传来的）
      hpId: this.$route.query.hpId,
      // smId：套餐 id，来自路由参数
      smId: this.$route.query.smId,
      // date：体检日期（yyyy-MM-dd 字符串），来自路由参数，下单时作为 orderDate 提交
      date: this.$route.query.date,
      // mode：预约方式（0=本人 1=家属），来自路由参数，决定"体检人"一行是展示还是输入
      mode: parseInt(this.$route.query.mode || 0),
      // hospital：医院对象，mounted 调 /hospital/getHospitalById 填充，初始 null
      hospital: null,
      // setmeal：套餐对象，mounted 调 /setmeal/getSetmealById 填充，初始 null
      setmeal: null,
      // familyName：家属预约时用户手动输入的家属姓名（mode=1 时才需要填）
      familyName: ''
    }
  },
  // mounted：组件挂载完成后并发请求两个详情接口，填充订单展示信息：
  // 1. POST /hospital/getHospitalById（参数 { hpId }）→ 医院 name/businessHours/deadline；
  // 2. POST /setmeal/getSetmealById（参数 { smId }）→ 套餐 name/price
  mounted() {
    // 请求 1：POST /hospital/getHospitalById，参数 { hpId } 查医院详情
    request.post('/hospital/getHospitalById', { hpId: this.hpId }).then((res) => {
      // 把医院对象存入 hospital，页面"体检医院/营业时间/采集截止"随之显示
      this.hospital = res.data
    })
    // 请求 2：POST /setmeal/getSetmealById，参数 { smId } 查套餐详情（与请求 1 并发）
    request.post('/setmeal/getSetmealById', { smId: this.smId }).then((res) => {
      // 把套餐对象存入 setmeal，页面"体检套餐/总价"随之显示
      this.setmeal = res.data
    })
  },
  methods: {
    // fmtDate：日期格式化——把路由参数里的 "yyyy-MM-dd" 转成 "yyyy年M月d日" 展示，
    // parseInt 是为了去掉月/日的前导零（如 03 -> 3）；date 为空返回空串兜底
    fmtDate(date) {
      // 入参为空直接返回空串，避免模板渲染报错
      if (!date) {
        return ''
      }
      // 按 "-" 切成 [年, 月, 日] 三段
      const arr = String(date).split('-')
      // 拼成"X年X月X日"；parseInt 去掉月/日的前导零（03 -> 3）
      return `${arr[0]}年${parseInt(arr[1])}月${parseInt(arr[2])}日`
    },
    // pay：提交订单（点击"提交订单"按钮）
    // 业务逻辑分步：
    // 1. 家属预约（mode=1）时校验必须填写体检人姓名 familyName，否则 toast 提示并中断；
    // 2. 先调用 POST /orders/getOrdersByUserId（参数 { userId }）查该用户"未归档(未完成)"的预约数量：
    //    返回 > 0 说明已有未完成订单，toast 提示先完成或取消，防止重复预约（业务限制：一人同时只能有一笔未完成预约）；
    // 3. 没有未完成预约时，调用 POST /orders/saveOrders 正式下单，参数：
    //    { orderDate 体检日期(yyyy-MM-dd), userId 用户手机号, hpId 医院id, smId 套餐id }；
    //    订单创建后 state 默认为 1（待体检），体检完成后变为 2（已完成）；
    // 4. 后端返回新订单 id（res2.data），跳转预约成功页 /appointmentSuccess，
    //    并通过 query 带上 orderId、hpId、smId 供成功页展示
    pay() {
      // 校验：家属预约（mode=1）时体检人姓名 familyName 必填，为空就 toast 提示并中断
      if (this.mode === 1 && !this.familyName) {
        toast('请输入体检人姓名')
        return
      }
      // 先判断是否有未归档(未完成)的预约
      // 调 POST /orders/getOrdersByUserId，参数 { userId }，返回该用户未完成预约的数量
      request.post('/orders/getOrdersByUserId', { userId: this.user.userId }).then((res) => {
        // 数量 > 0：已有一笔未完成预约，业务限制不允许再下单，toast 提示后结束
        if (res.data > 0) {
          toast('您有未完成的体检预约，请先完成或取消预约')
        } else {
          // 没有未完成预约：正式下单，调 POST /orders/saveOrders，
          // 参数 orderDate 体检日期(yyyy-MM-dd)、userId 用户手机号、hpId 医院 id、smId 套餐 id；
          // 订单创建后 state 默认 1（待体检），体检完成后变 2（已完成）
          request
            .post('/orders/saveOrders', {
              orderDate: this.date,
              userId: this.user.userId,
              hpId: this.hpId,
              smId: this.smId
            })
            .then((res2) => {
              // res2.data 是后端返回的新订单 id
              const orderId = res2.data
              // 下单成功：跳转预约成功页 /appointmentSuccess，
              // query 带上 orderId、hpId、smId 供成功页/后续扩展使用
              this.$router.push({
                path: '/appointmentSuccess',
                query: { orderId: orderId, hpId: this.hpId, smId: this.smId }
              })
            })
        }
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

<!-- 本页样式：引入评审框架的 confirmorder.css；font-awesome 与 reset.css 已在 main.js 全局引入；
     下面是对表单里 input 的补充样式（家属姓名输入框去边框、贴合表格风格） -->
<style scoped>
    @import url("../assets/prj/css/confirmorder.css");

    section table input {
        border: none;
        outline: none;
        font-size: 3.6vw;
        color: #555;
        width: 96%;
    }
</style>
