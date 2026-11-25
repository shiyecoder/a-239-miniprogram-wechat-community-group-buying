<template>
  <div class="page-container">
    <div class="search-bar">
      <el-button type="success" @click="openDialog()"><el-icon><Plus /></el-icon>新增菜单</el-button>
    </div>

    <!-- 菜单树表格 -->
    <el-table :data="menuTree" row-key="id" :tree-props="{ children: 'children' }" stripe v-loading="loading" default-expand-all>
      <el-table-column prop="menuName" label="菜单名称" min-width="180" />
      <el-table-column prop="path" label="路由路径" min-width="150" />
      <el-table-column prop="icon" label="图标" min-width="100">
        <template #default="{ row }">
          <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          <span>{{ row.icon || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
      <el-table-column prop="menuType" label="类型" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.menuType === 0 ? '' : 'success'" size="small">{{ row.menuType === 0 ? '目录' : '菜单' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-button type="success" link size="small" @click="openDialog(null, row.id)" v-if="!row.parentId">添加子菜单</el-button>
          <el-popconfirm title="确定删除该菜单？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑菜单' : '新增菜单'" width="480px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="上级菜单">
          <el-select v-model="form.parentId" placeholder="无(顶级菜单)" clearable style="width: 100%">
            <el-option v-for="m in parentMenus" :key="m.id" :label="m.menuName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="form.path" placeholder="如 /user" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="Element Plus图标名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.menuType">
            <el-radio :label="0">目录</el-radio>
            <el-radio :label="1">菜单</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const menuTree = ref([])
const menuList = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const form = ref({})
const rules = { menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }

// 获取顶级菜单作为上级选项
const parentMenus = computed(() => menuList.value.filter(m => !m.parentId))

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/menu/tree')
    menuTree.value = res.data || []
    const listRes = await request.get('/menu/list')
    menuList.value = listRes.data || []
  } finally { loading.value = false }
}

const openDialog = (row, parentId) => {
  if (row) {
    form.value = { ...row }
  } else {
    form.value = { menuName: '', path: '', icon: '', sortOrder: 0, menuType: 1, parentId: parentId || null }
  }
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) { await request.put('/menu/update', form.value); ElMessage.success('更新成功') }
    else { await request.post('/menu/add', form.value); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  })
}

const handleDelete = async (id) => { await request.delete(`/menu/${id}`); ElMessage.success('删除成功'); loadData() }
onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
</style>
