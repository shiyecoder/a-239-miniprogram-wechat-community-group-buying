<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.roleName" placeholder="搜索角色名称" clearable style="width: 180px" @clear="loadData" />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <el-button type="success" @click="openDialog()"><el-icon><Plus /></el-icon>新增</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="roleName" label="角色名称" min-width="120" />
      <el-table-column prop="roleCode" label="角色标识" min-width="120" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-button type="warning" link size="small" @click="openPermission(row)">分配权限</el-button>
          <el-popconfirm title="确定删除该角色？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '新增角色'" width="480px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="如：管理员" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="如：admin" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限弹窗 -->
    <el-dialog v-model="permVisible" title="分配菜单权限" width="420px" :close-on-click-modal="false">
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        show-checkbox
        node-key="id"
        :props="{ label: 'menuName', children: 'children' }"
        :default-checked-keys="checkedMenuIds"
        default-expand-all
      />
      <template #footer>
        <el-button @click="permVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const permVisible = ref(false)
const formRef = ref()
const menuTreeRef = ref()
const menuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)
const query = ref({ roleName: '', pageNum: 1, pageSize: 10 })
const form = ref({})
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/role/list', { params: query.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
const openDialog = (row) => {
  form.value = row ? { ...row } : { roleName: '', roleCode: '', description: '' }
  dialogVisible.value = true
}
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) { await request.put('/role/update', form.value); ElMessage.success('更新成功') }
    else { await request.post('/role/add', form.value); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  })
}
const handleDelete = async (id) => { await request.delete(`/role/${id}`); ElMessage.success('删除成功'); loadData() }

// 分配权限
const openPermission = async (row) => {
  currentRoleId.value = row.id
  const [treeRes, idsRes] = await Promise.all([
    request.get('/menu/tree'),
    request.get(`/role/menuIds/${row.id}`)
  ])
  menuTree.value = treeRes.data || []
  // 只选中叶子节点
  const allIds = idsRes.data || []
  const leafIds = getLeafIds(menuTree.value, allIds)
  checkedMenuIds.value = leafIds
  permVisible.value = true
}

// 获取叶子节点ID
const getLeafIds = (tree, ids) => {
  const result = []
  const walk = (nodes) => {
    nodes.forEach(n => {
      if (n.children && n.children.length > 0) {
        walk(n.children)
      } else if (ids.includes(n.id)) {
        result.push(n.id)
      }
    })
  }
  walk(tree)
  return result
}

const handleAssign = async () => {
  const checkedKeys = menuTreeRef.value.getCheckedKeys()
  const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
  const menuIds = [...checkedKeys, ...halfCheckedKeys]
  await request.post('/role/assignMenus', { roleId: currentRoleId.value, menuIds: menuIds })
  ElMessage.success('权限分配成功')
  permVisible.value = false
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
