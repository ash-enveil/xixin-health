<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回上一页），中间标题"体检机构"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>体检机构</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 体检机构（医院）列表：v-for 遍历 data.hospitalList 渲染，key 用医院主键 hpId，
         每个卡片包含：机构名称（带下拉箭头）、机构大图+信息表（电话/地址/营业时间/采集截止）、
         底部两个操作按钮（电话咨询 / 预约体检） -->
    <ul class="hospital">
      <li v-for="hospital in hospitalList" :key="hospital.hpId">
        <!-- 机构名称标题 -->
        <h3>
          {{ hospital.name }}
          <i class="fa fa-angle-down"></i>
        </h3>
        <!-- 机构详情区：左边机构图片，右边信息表格（数据来自 /hospital/listHospital 接口返回的每个医院对象） -->
        <div class="hospita-info">
          <img :src="getHospitalImg(hospital)" alt="" />
          <table>
            <tr>
              <td>电话</td>
              <td>{{ hospital.telephone }}</td>
            </tr>
            <tr>
              <td>地址</td>
              <td>{{ hospital.address }}</td>
            </tr>
            <tr>
              <td>营业时间</td>
              <td>{{ hospital.businessHours }}</td>
            </tr>
            <tr>
              <td>采集截止</td>
              <td>{{ hospital.deadline }}</td>
            </tr>
          </table>
        </div>
        <!-- 操作按钮区："电话咨询"弹 toast 显示该院电话；"预约体检"带着医院 id 跳套餐列表页 -->
        <div class="about">
          <p @click="contact(hospital)"><i class="fa fa-volume-control-phone"></i>电话咨询</p>
          <p @click="toSetmeal(hospital)"><i class="fa fa-plus"></i>预约体检</p>
        </div>
      </li>
    </ul>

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
  // 组件名：Hospital 体检机构列表页（路由 /hospital），
  // 是预约流程第 2 步：从预约页带 mode 参数进来，选择医院后跳套餐页
  name: 'Hospital',
  data() {
    return {
      // mode：预约方式（来自上一页 Appointment 的路由参数 this.$route.query.mode），
      // 0=给本人预约，1=给家属预约；parseInt 转数字，缺省按 0（本人）处理。
      // 这个值会在点"预约体检"时原样继续传给套餐页，一路传到确认订单
      mode: parseInt(this.$route.query.mode || 0),
      // hospitalList：体检机构列表，mounted 时调用后端接口填充，初始为空数组
      hospitalList: []
    }
  },
  // mounted：组件挂载完成后自动调用后端接口拉取医院列表
  // POST /hospital/listHospital，参数 { state: 1 }（1=营业中/上架状态的机构），
  // 返回结果（医院对象数组：hpId、name、telephone、address、businessHours、deadline、picture 等）
  // 直接赋给 this.hospitalList，页面列表随响应式自动渲染
  mounted() {
    // 调后端接口 POST /hospital/listHospital，参数 { state: 1 }（1=营业中/上架状态的机构）
    request.post('/hospital/listHospital', { state: 1 }).then((res) => {
      // 把返回的医院对象数组赋给 hospitalList，页面列表随响应式自动渲染
      this.hospitalList = res.data
    })
  },
  methods: {
    // 将数据库中的 /images/hospitalN.jpg 映射为评审框架的医院图片
    // getHospitalImg：根据后端返回的 picture 字段选本地图片——
    // picture 里含 "hospital2" 就用 hospita2.png，否则默认 hospita1.png；
    // 作用：后端图片地址在前端项目里不存在，这里做一层"本地图片映射"兜底
    getHospitalImg(hospital) {
      // 取出该医院的 picture 字段；为空时兜底成空串，避免下面 indexOf 报错
      const picture = hospital.picture || ''
      // picture 里含 "hospital2" 字样就映射到本地图片 hospita2.png
      if (picture.indexOf('hospital2') !== -1) {
        return require('@/assets/prj/img/hospita2.png')
      }
      // 其余情况统一用默认医院图 hospita1.png
      return require('@/assets/prj/img/hospita1.png')
    },
    // contact：电话咨询（点击"电话咨询"按钮），课程项目不真实拨号，
    // 用 toast 弹出该院的联系电话 hospital.telephone
    contact(hospital) {
      // 课程项目不真实拨号，用 toast 把该院联系电话弹出来
      toast('客服电话：' + hospital.telephone)
    },
    // toSetmeal：预约体检（点击"预约体检"按钮）
    // 跳转到套餐列表页 /setmeal，并通过 query 带上两个参数：
    //   hpId —— 该医院的 id（套餐页按医院过滤/传给下一页）；
    //   mode —— 预约方式（0=本人 1=家属），从上一页接收后继续向下传递
    toSetmeal(hospital) {
      // 编程式导航跳套餐页 /setmeal，query 携带 hpId（该院 id）和 mode（预约方式，继续向下传）
      this.$router.push({ path: '/setmeal', query: { hpId: hospital.hpId, mode: this.mode } })
    },
    // notOpen：占位功能的统一提示（底部"商城""发现"暂未开放）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 hospital.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/hospital.css");
</style>
