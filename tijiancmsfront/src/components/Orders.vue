<template>
  <div class="page">
    <!-- 头栏 -->
    <!-- 顶部头栏：左侧系统 Logo + 名称，右侧显示当前登录医生的真实姓名
         （doctor 来自 data，登录时已从 sessionStorage 中还原） -->
    <div class="header">
      <div class="header-title">
        <span class="neusoft">Neusoft</span>
        <span class="sys-name">体检报告管理系统</span>
      </div>
      <!-- {{ }} 插值表达式：把 data 中的数据显示到页面；realName 是后端返回的医生姓名 -->
      <div class="header-right">医生: {{ doctor.realName }}</div>
    </div>

    <div class="main">
      <!-- 左侧查询面板 -->
      <!-- 左侧查询面板：多条件组合查询体检订单，点"查询"按当前条件刷新右侧表格，
           点"重置"清空全部条件恢复默认。所有条件都绑定在 data.query 对象上 -->
      <div class="search-panel">
        <div class="panel-title">体检客户查询</div>
        <div class="panel-form">
          <!-- 条件1：手机号码。el-input 输入框，v-model 双向绑定 query.phoneNum；
               clearable 属性：输入内容后右侧出现小叉，可一键清空 -->
          <div class="form-label">手机号码</div>
          <el-input v-model="query.phoneNum" placeholder="请输入手机号码" size="small" clearable />
          <!-- 条件2：姓名。绑定 query.realName -->
          <div class="form-label">姓名</div>
          <el-input v-model="query.realName" placeholder="请输入姓名" size="small" clearable />
          <!-- 条件3：性别单选。el-radio-group 单选组 + el-radio 单选项。
               ★技术点：el-radio 的 :label 属性是"选中后赋给 v-model 的值"（不是显示文字），
               这里用数字 1=男、0=女，与数据库存储保持一致；query.sex 为 null 表示不限 -->
          <div class="form-label">性别</div>
          <el-radio-group v-model="query.sex" size="small">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="0">女</el-radio>
          </el-radio-group>
          <div class="form-label">套餐类型</div>
          <!-- 条件4：套餐类型下拉框 el-select。
               v-for 遍历 data.setmealList（页面 created 时调后端接口查回）动态生成选项；
               :key 唯一键优化渲染；:label 是用户看到的套餐名称，:value 是选中后
               存入 query.smId 的套餐 id；clearable 可清空（清空即不限套餐） -->
          <el-select v-model="query.smId" placeholder="请选择" size="small" clearable>
            <el-option v-for="sm in setmealList" :key="sm.smId" :label="sm.name" :value="sm.smId" />
          </el-select>
          <div class="form-label">体检日期</div>
          <!-- 条件5：体检日期 el-date-picker 日期选择器。
               绑定到 data 里单独的 orderDate（不直接绑 query）；
               type="date" 只选日期不选时间；
               value-format="YYYY-MM-DD" 把选中值格式化成"年-月-日"字符串与后端格式对应，
               发请求前在 loadOrders() 里再同步给 query.beginDate/endDate -->
          <el-date-picker
            v-model="orderDate"
            type="date"
            placeholder="请选择日期"
            size="small"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
          <div class="form-label">是否归档</div>
          <!-- 条件6：是否归档（本质是按订单状态 state 字段筛选）。
               ★业务约定：订单 state=1 → 待体检/未归档（医生端默认查看，报告可继续编辑）；
                           state=2 → 体检已完成/已归档（用户端可查看报告） -->
          <el-radio-group v-model="query.state" size="small">
            <el-radio :label="1">未归档</el-radio>
            <el-radio :label="2">已归档</el-radio>
          </el-radio-group>
          <!-- 操作按钮组：查询 → handleSearch()（回到第 1 页重新查询）；
               重置 → resetQuery()（清空条件恢复默认后重新查询） -->
          <div class="btn-group">
            <el-button type="primary" size="small" @click="handleSearch">查询</el-button>
            <el-button type="warning" size="small" @click="resetQuery">重置</el-button>
          </div>
        </div>
      </div>

      <!-- 右侧订单列表 -->
      <!-- 右侧订单表格（ElementPlus 的 el-table 组件），常用属性说明：
           · :data="ordersList"  表格数据源（数组，来自后端分页接口），一个元素渲染一行
           · v-loading="loading" 数据加载期间显示"转圈"遮罩，防止重复提交
           · 每个 <el-table-column> 定义一列：prop 直接取行对象的字段显示；
             label 是表头文字；width 固定列宽(像素)；min-width 弹性最小列宽；align 居中
           · 需要"加工/取嵌套对象"的列不用 prop，改用 <template #default="scope">
             自定义单元格内容，scope.row 即当前行数据对象 -->
      <div class="table-panel">
        <el-table :data="ordersList" v-loading="loading" size="small">
          <!-- 预约编号：prop 直接取行对象的 orderId 字段显示 -->
          <el-table-column prop="orderId" label="预约编号" width="90" align="center" />
          <!-- 手机号码：本系统用手机号作为用户表唯一编号（userId） -->
          <el-table-column prop="userId" label="手机号码" width="115" align="center" />
          <!-- 真实姓名：用户信息在关联对象 users 里，无法用 prop 直取，
               改用 #default 作用域插槽取 scope.row.users.realName；
               外层加三元判断是防止个别订单没有关联用户时报错 -->
          <el-table-column label="真实姓名" width="90" align="center">
            <template #default="scope">{{ scope.row.users ? scope.row.users.realName : '' }}</template>
          </el-table-column>
          <!-- 性别：sex 存的是数字(1男/0女)，调 methods 的 formatSex 转成中文显示 -->
          <el-table-column label="性别" width="55" align="center">
            <template #default="scope">{{ formatSex(scope.row.users ? scope.row.users.sex : null) }}</template>
          </el-table-column>
          <!-- 体检套餐类型：取关联对象 setmeal.name（后端做了多表关联查询一起返回） -->
          <el-table-column label="体检套餐类型" min-width="150" align="center">
            <template #default="scope">{{ scope.row.setmeal ? scope.row.setmeal.name : '' }}</template>
          </el-table-column>
          <!-- 体检医院：取关联对象 hospital.name -->
          <el-table-column label="体检医院" min-width="150" align="center">
            <template #default="scope">{{ scope.row.hospital ? scope.row.hospital.name : '' }}</template>
          </el-table-column>
          <!-- 体检日期：直接显示 orderDate（格式 yyyy-MM-dd） -->
          <el-table-column prop="orderDate" label="体检日期" width="105" align="center" />
          <!-- 操作列：每行一个"编辑体检报告"按钮，点击调 goReport(当前行对象) 跳到报告页 -->
          <el-table-column label="操作" width="110" align="center">
            <template #default="scope">
              <el-button type="text" class="edit-btn" @click="goReport(scope.row)">编辑体检报告</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页区域：ElementPlus 分页组件 el-pagination，常用属性说明：
             · :current-page  当前页码（绑定 query.pageNum）
             · :page-size     每页条数（query.pageSize=10，与后端分页参数一致）
             · layout         内部排版：prev 上一页箭头 / pager 页码列表 / next 下一页 / total 总条数
             · :total         数据总条数（后端返回，用于算出总页数）
             · @current-change 用户点击某页码时触发 handlePageChange，自动传入新页码 -->
        <div class="pagination-wrap">
          <el-pagination
            :current-page="query.pageNum"
            :page-size="query.pageSize"
            layout="prev, pager, next, total"
            :total="total"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
// 导入 common.js 封装好的 axios 实例（baseURL 已指向后端 8083）
import request from '../common'
// 导入 ElementPlus 消息提示（查询失败时弹红色错误提示用）
import { ElMessage } from 'element-plus'

// 订单管理页组件（医生登录后的主工作台）
export default {
  // 组件名
  name: 'CmsOrders',
  // data：页面全部响应式数据
  data() {
    return {
      // 当前登录医生：登录时存入 sessionStorage 的是 JSON 字符串，
      // 这里用 JSON.parse 还原成对象；取不到时用 '{}' 兜底避免解析报错。
      // 用于头栏显示医生姓名
      doctor: JSON.parse(sessionStorage.getItem('doctor') || '{}'),
      // query：查询条件 + 分页参数，整个对象会原样 POST 给后端分页查询接口
      query: {
        // 当前页码，默认第 1 页
        pageNum: 1,
        // 每页条数，每页 10 条
        pageSize: 10,
        // 查询条件：手机号码（空串=不限）
        phoneNum: '',
        // 查询条件：姓名（空串=不限）
        realName: '',
        // 查询条件：性别（1=男 0=女，null=不限）
        sex: null,
        // 查询条件：套餐类型 id（null=不限）
        smId: null,
        // 查询条件：体检日期起（由日期选择器的 orderDate 同步而来）
        beginDate: '',
        // 查询条件：体检日期止（本系统只选单日，起止相同）
        endDate: '',
        // ★订单状态：1=待体检(未归档)，2=已完成(已归档，用户可查看报告)；默认查未归档
        state: 1
      },
      // orderDate：日期选择器单独绑定的值，请求前同步到 query.beginDate/endDate
      orderDate: null,
      // ordersList：右侧表格的数据源（当前页的订单数组，元素含关联的 users/setmeal/hospital）
      ordersList: [],
      // total：符合条件的订单总条数（后端返回），供分页组件计算总页数
      total: 0,
      // setmealList：套餐类型下拉框的选项列表（页面加载时从后端查询）
      setmealList: [],
      // loading：表格加载遮罩开关，发请求前置 true，返回后置 false
      loading: false
    }
  },
  // created 生命周期钩子：组件创建完成、还未渲染时执行，适合做初始化的数据请求。
  // 进入页面先加载套餐下拉选项，再按默认条件（未归档、第 1 页）加载订单列表
  created() {
    // 先加载套餐下拉选项（供左侧"套餐类型"下拉框使用）
    this.loadSetmeal()
    // 再按默认条件（未归档 state=1、第 1 页）加载订单表格
    this.loadOrders()
  },
  // methods：本页所有数据加载与事件处理方法
  methods: {
    // 加载套餐下拉
    // 功能：查询全部体检套餐，填充左侧"套餐类型"下拉框选项
    // 调用接口：POST /setmeal/listSetmeal（无参数，返回套餐数组）
    // 后端结果赋给 data.setmealList，供模板里 el-option 的 v-for 渲染
    loadSetmeal() {
      // POST /setmeal/listSetmeal：查询全部体检套餐（无需请求参数）
      request.post('/setmeal/listSetmeal').then((res) => {
        // res.data 为套餐数组（空时 [] 兜底），赋给下拉框数据源 setmealList
        this.setmealList = res.data || []
      })
    },
    // 加载订单分页列表(单日期 → beginDate=endDate)
    // 功能：核心查询方法 —— 把左侧查询面板的条件 + 分页参数整体提交给后端，
    //       返回当前页订单列表（含关联的 users/setmeal/hospital）和总条数
    // 调用接口：POST /orders/listOrders，请求体就是 data.query 整个对象
    // 参数说明：pageNum/pageSize 分页；phoneNum/realName/sex/smId/state 过滤条件；
    //           beginDate/endDate 日期范围（日期选择器只选单日，所以起止传同一天）
    // 分步：① loading 置 true，表格显示加载遮罩
    //       ② 把日期选择器的 orderDate 同步为 beginDate=endDate（未选日期则传空串=不限）
    //       ③ 发请求：成功后 res.data.list 是当前页订单数组、res.data.total 是总条数，
    //          分别赋给 ordersList 和 total，表格与分页组件自动刷新
    //       ④ 无论成功失败最后都把 loading 置 false 关掉遮罩（失败时另弹红色提示）
    loadOrders() {
      // ① 打开表格加载遮罩（请求返回后再关闭）
      this.loading = true
      // ② 同步日期条件：选了日期则 beginDate=该日期，未选则空串=不限（|| 短路取默认值）
      this.query.beginDate = this.orderDate || ''
      // 起止传同一天（本系统日期选择器只选单日）
      this.query.endDate = this.orderDate || ''
      // ③ POST /orders/listOrders：请求体就是 query 整个对象（分页参数+全部过滤条件）
      request.post('/orders/listOrders', this.query).then((res) => {
        // res.data.list：当前页订单数组（空时 [] 兜底），赋给表格数据源
        this.ordersList = res.data.list || []
        // res.data.total：符合条件的总条数，赋给分页组件计算总页数
        this.total = res.data.total || 0
        // 数据返回后关闭加载遮罩
        this.loading = false
      }).catch(() => {
        // 请求失败（后端未启动/网络异常）弹红色错误提示
        ElMessage.error('查询订单失败，请检查服务器是否启动')
        // 失败也必须关掉遮罩，否则表格会一直转圈
        this.loading = false
      })
    },
    // 查询
    // 功能：点击"查询"按钮触发 —— 按当前条件重新查询订单
    // 要点：先把页码重置回第 1 页（否则若正停在第 5 页再查，可能查出空页），再调 loadOrders()
    handleSearch() {
      // 页码强制重置回第 1 页（防止当前停在第 N 页时查询结果落在空页上）
      this.query.pageNum = 1
      // 按当前查询条件重新加载订单列表
      this.loadOrders()
    },
    // 重置
    // 功能：点击"重置"按钮触发 —— 把查询条件整体恢复初始值：手机号/姓名清空、
    //       性别与套餐恢复"不限"、日期清空、状态恢复默认 1=未归档；
    //       日期选择器清空后页码回第 1 页，再重新加载列表
    resetQuery() {
      // 整体重置查询条件对象为初始值（各字段含义与 data() 中的注释一一对应）
      this.query = {
        pageNum: 1,
        pageSize: 10,
        phoneNum: '',
        realName: '',
        sex: null,
        smId: null,
        beginDate: '',
        endDate: '',
        state: 1
      }
      // 日期选择器的值也一并清空（恢复"不限日期"）
      this.orderDate = null
      // 重置完成后立刻按默认条件重新查询列表
      this.loadOrders()
    },
    // 页码变化
    // 功能：用户点击 el-pagination 的某个页码时自动触发，参数 page 是新页码；
    //       更新 query.pageNum 后重新调 loadOrders() 加载对应页的数据
    handlePageChange(page) {
      // page：分页组件自动传入的新页码，先更新到查询参数里
      this.query.pageNum = page
      // 再按新页码重新加载该页订单数据
      this.loadOrders()
    },
    // 跳转编辑体检报告
    // 功能：点击某行"编辑体检报告"按钮时触发，参数 row 是该行订单对象
    // 跳转方式：$router.push 编程式导航到 /report 报告编辑页，
    // 并通过 query 参数把 orderId 带过去（URL 形如 #/report?orderId=xxx）；
    // 报告页用 this.$route.query.orderId 接收，只编辑这一个订单的报告
    goReport(row) {
      // $router.push 编程式导航到 /report 报告页；query 把该行订单号带过去
      // （URL 形如 #/report?orderId=xxx，报告页用 this.$route.query.orderId 接收）
      this.$router.push({ path: '/report', query: { orderId: row.orderId } })
    },
    // 工具方法：把性别的数字编码转成中文（1=男，0=女，其他/空 显示 "-"）
    formatSex(sex) {
      // 性别为 1 → 显示"男"
      if (sex === 1) return '男'
      // 性别为 0 → 显示"女"
      if (sex === 0) return '女'
      // 其他/空值 → 显示占位符 "-"
      return '-'
    }
  }
}
</script>

<style scoped>
/* ==================================================================
   订单管理页样式（scoped：只作用于本组件）
   布局：.page 整页白底；.header 顶部头栏（56px 高，内容左右两端对齐）；
   .main 左右两栏 flex —— 左侧 210px 蓝灰色查询面板(.search-panel，flex-shrink:0 不被压缩)，
   右侧 .table-panel 弹性占满剩余宽度，放订单表格(.edit-btn 蓝色文字按钮)和分页
   ================================================================== */
/* .page：整页容器 —— 最小高度占满视口、白底 */
.page {
  min-height: 100vh;
  background: #fff;
}

/* .header：顶部头栏 —— 固定 56px 高、白底、底部 1px 分隔线，
   flex + space-between 让左侧 Logo 与右侧医生姓名分居两端、垂直居中 */
.header {
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #e5e5e5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

/* .header-title：头栏左侧标题组 —— flex 排列，baseline 基线对齐，
   gap 10px 控制"Neusoft"与系统名称两个 span 的间距 */
.header-title {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

/* .neusoft：头栏 Logo 字样 —— 22px 加粗斜体主题蓝 */
.neusoft {
  font-size: 22px;
  font-weight: bold;
  font-style: italic;
  color: #0b57a4;
}

/* .sys-name：系统名称"体检报告管理系统" —— 17px 加粗主题蓝 */
.sys-name {
  font-size: 17px;
  font-weight: bold;
  color: #0b57a4;
}

/* .header-right：头栏右侧医生姓名 —— 14px 灰色小字 */
.header-right {
  font-size: 14px;
  color: #888;
}

/* .main：头栏下方主体区 —— flex 左右两栏布局，stretch 让两栏等高，
   最小高度 = 视口高度减去 56px 头栏 */
.main {
  display: flex;
  align-items: stretch;
  min-height: calc(100vh - 56px);
}

/* .search-panel：左侧查询面板 —— 固定宽 210px，flex-shrink:0 保证不被右侧挤压，
   蓝灰底色 + 内边距留白 */
.search-panel {
  width: 210px;
  flex-shrink: 0;
  background: #dfe8f3;
  padding: 16px 14px;
}

/* .panel-title：面板标题"体检客户查询" —— 15px 加粗深灰，下外边距与表单隔开 */
.panel-title {
  font-size: 15px;
  font-weight: bold;
  color: #333;
  margin-bottom: 14px;
}

/* .form-label：每个查询条件的文字标签 —— 13px 灰色，
   上下外边距控制与输入框的间距 */
.form-label {
  font-size: 13px;
  color: #555;
  margin: 10px 0 4px;
}

/* .btn-group：查询/重置按钮组 —— 上外边距隔开表单，flex 横向排列 */
.btn-group {
  margin-top: 16px;
  display: flex;
}

/* .table-panel：右侧表格面板 —— flex:1 弹性占满头栏右侧剩余宽度 */
.table-panel {
  flex: 1;
  padding: 16px 20px;
}

/* .edit-btn：表格操作列"编辑体检报告"按钮 —— ElementPlus type=text 文字按钮，染主题蓝 */
.edit-btn {
  color: #0b57a4;
}

/* .pagination-wrap：分页条容器 —— 上外边距与表格隔开，flex 左对齐排列 */
.pagination-wrap {
  margin-top: 14px;
  display: flex;
  justify-content: flex-start;
}
</style>
