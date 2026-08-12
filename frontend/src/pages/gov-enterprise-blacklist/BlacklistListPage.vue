<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getApiErrorMessage } from '../../api/apiError';
import { setBasicAuth } from '../../api/httpClient';
import BlacklistFormDialog from './BlacklistFormDialog.vue';
import {
  BlacklistEntry,
  BlacklistType,
  createBlacklistEntry,
  deleteBlacklistEntry,
  listBlacklistEntries,
  updateBlacklistEntry,
} from './api/blacklistApi';

const loading = ref(false);
const entries = ref<BlacklistEntry[]>([]);
const total = ref(0);
const saving = ref(false);
const dialogVisible = ref(false);
const dialogMode = ref<'create' | 'edit'>('create');
const selectedEntry = ref<BlacklistEntry | null>(null);

const auth = reactive({
  username: 'operator' as 'viewer' | 'operator',
  password: 'operator',
});

const filters = reactive({
  keyword: '',
  blacklistType: '' as BlacklistType | '',
  sort: 'operatedAt,desc',
});

const pagination = reactive({
  page: 1,
  size: 20,
});

const typeOptions = [
  { value: 'ARREARS_MALICIOUS', label: '恶意欠费' },
  { value: 'COMPLAINT', label: '投诉' },
  { value: 'FRAUD', label: '欺诈' },
  { value: 'OTHER', label: '其他' },
];

const hasWritePermission = () => auth.username === 'operator';

async function loadData() {
  loading.value = true;
  try {
    const response = await listBlacklistEntries({
      page: pagination.page - 1,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      blacklistType: filters.blacklistType || undefined,
      sort: filters.sort,
    });

    if (!response.success) {
      throw new Error(response.error?.message ?? '加载失败');
    }

    entries.value = response.data.content;
    total.value = response.data.totalElements;
  } catch (error) {
    ElMessage.error(getApiErrorMessage(error, '加载失败'));
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  pagination.page = 1;
  loadData();
}

function handleSortChange({ prop, order }: { prop: string; order: string | null }) {
  if (!prop || !order) {
    filters.sort = 'operatedAt,desc';
  } else {
    filters.sort = `${prop},${order === 'ascending' ? 'asc' : 'desc'}`;
  }
  loadData();
}

function handlePageChange(page: number) {
  pagination.page = page;
  loadData();
}

function handleSizeChange(size: number) {
  pagination.size = size;
  pagination.page = 1;
  loadData();
}

function applyAuth() {
  setBasicAuth(auth.username, auth.password);
  loadData();
}

function openCreateDialog() {
  dialogMode.value = 'create';
  selectedEntry.value = null;
  dialogVisible.value = true;
}

function openEditDialog(row: BlacklistEntry) {
  dialogMode.value = 'edit';
  selectedEntry.value = row;
  dialogVisible.value = true;
}

async function submitForm(payload: {
  brNumber: string;
  blacklistType: BlacklistType;
  reason: string;
  remark?: string;
  version?: number;
}) {
  saving.value = true;
  try {
    let response;
    if (dialogMode.value === 'create') {
      response = await createBlacklistEntry({
        brNumber: payload.brNumber,
        blacklistType: payload.blacklistType,
        reason: payload.reason,
        remark: payload.remark,
      });
    } else {
      if (!selectedEntry.value) {
        return;
      }
      response = await updateBlacklistEntry(selectedEntry.value.id, {
        blacklistType: payload.blacklistType,
        reason: payload.reason,
        remark: payload.remark,
        version: payload.version ?? selectedEntry.value.version,
      });
    }

    if (!response.success) {
      throw new Error(response.error?.message ?? '保存失败');
    }
    ElMessage.success(dialogMode.value === 'create' ? '新增成功' : '修改成功');
    dialogVisible.value = false;
    loadData();
  } catch (error) {
    ElMessage.error(getApiErrorMessage(error, '保存失败'));
  } finally {
    saving.value = false;
  }
}

async function handleDelete(row: BlacklistEntry) {
  try {
    await ElMessageBox.confirm(`确认删除 BR 号 ${row.brNumber} 这条记录吗？`, '提示', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning',
    });

    const response = await deleteBlacklistEntry(row.id);
    if (!response.success) {
      throw new Error(response.error?.message ?? '删除失败');
    }
    ElMessage.success('删除成功');
    loadData();
  } catch (error) {
    if (error !== 'cancel' && !(error instanceof Error && error.message === 'cancel')) {
      ElMessage.error(getApiErrorMessage(error, '删除失败'));
    }
  }
}

onMounted(() => {
  setBasicAuth(auth.username, auth.password);
  loadData();
});
</script>

<template>
  <div class="page">
    <h1>政企黑名单管理</h1>

    <div class="auth-bar">
      <el-select v-model="auth.username" style="width: 140px" @change="applyAuth">
        <el-option label="viewer (只读)" value="viewer" />
        <el-option label="operator (可写)" value="operator" />
      </el-select>
      <el-button type="primary" plain @click="applyAuth">切换账号</el-button>
    </div>

    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索 BR 号或原因"
        clearable
        style="width: 240px"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="filters.blacklistType"
        placeholder="黑名单类型"
        clearable
        style="width: 180px"
      >
        <el-option
          v-for="option in typeOptions"
          :key="option.value"
          :label="option.label"
          :value="option.value"
        />
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button v-if="hasWritePermission()" type="success" @click="openCreateDialog">新增</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="entries"
      stripe
      style="width: 100%"
      @sort-change="handleSortChange"
    >
      <el-table-column prop="brNumber" label="BR 号" min-width="140" sortable="custom" />
      <el-table-column prop="blacklistTypeLabel" label="类型" min-width="120" />
      <el-table-column prop="reason" label="原因" min-width="200" show-overflow-tooltip />
      <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
      <el-table-column prop="operator" label="操作人" min-width="120" />
      <el-table-column prop="operatedAt" label="操作时间" min-width="180" sortable="custom" />
      <el-table-column v-if="hasWritePermission()" label="操作" min-width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEditDialog(row)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && entries.length === 0" description="暂无黑名单记录" />

    <div class="pagination">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <BlacklistFormDialog
      v-model:visible="dialogVisible"
      :mode="dialogMode"
      :loading="saving"
      :model="selectedEntry"
      @submit="submitForm"
    />
  </div>
</template>

<style scoped>
.page {
  padding: 24px;
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  align-items: center;
}

.auth-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
