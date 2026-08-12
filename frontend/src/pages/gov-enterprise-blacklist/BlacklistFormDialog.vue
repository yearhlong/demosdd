<script setup lang="ts">
import { computed, reactive, watch } from 'vue';
import type { BlacklistEntry, BlacklistType } from './api/blacklistApi';

type Mode = 'create' | 'edit';

const props = defineProps<{
  visible: boolean;
  mode: Mode;
  loading: boolean;
  model?: BlacklistEntry | null;
}>();

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void;
  (
    e: 'submit',
    payload: {
      brNumber: string;
      blacklistType: BlacklistType;
      reason: string;
      remark?: string;
      version?: number;
    },
  ): void;
}>();

const form = reactive({
  brNumber: '',
  blacklistType: 'FRAUD' as BlacklistType,
  reason: '',
  remark: '',
  version: 0,
});

const isEdit = computed(() => props.mode === 'edit');
const title = computed(() => (isEdit.value ? '修改黑名单记录' : '新增黑名单记录'));

const typeOptions: Array<{ value: BlacklistType; label: string }> = [
  { value: 'ARREARS_MALICIOUS', label: '恶意欠费' },
  { value: 'COMPLAINT', label: '投诉' },
  { value: 'FRAUD', label: '欺诈' },
  { value: 'OTHER', label: '其他' },
];

watch(
  () => [props.visible, props.mode, props.model] as const,
  () => {
    if (!props.visible) {
      return;
    }
    if (props.mode === 'edit' && props.model) {
      form.brNumber = props.model.brNumber;
      form.blacklistType = props.model.blacklistType;
      form.reason = props.model.reason;
      form.remark = props.model.remark ?? '';
      form.version = props.model.version;
    } else {
      form.brNumber = '';
      form.blacklistType = 'FRAUD';
      form.reason = '';
      form.remark = '';
      form.version = 0;
    }
  },
  { immediate: true },
);

function closeDialog() {
  emit('update:visible', false);
}

function submit() {
  emit('submit', {
    brNumber: form.brNumber.trim(),
    blacklistType: form.blacklistType,
    reason: form.reason.trim(),
    remark: form.remark.trim() || undefined,
    version: isEdit.value ? form.version : undefined,
  });
}
</script>

<template>
  <el-dialog :model-value="visible" :title="title" width="520px" @close="closeDialog">
    <el-form label-width="100px">
      <el-form-item label="BR 号" required>
        <el-input v-model="form.brNumber" :disabled="isEdit" maxlength="20" />
      </el-form-item>
      <el-form-item label="黑名单类型" required>
        <el-select v-model="form.blacklistType" style="width: 100%">
          <el-option
            v-for="option in typeOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="原因" required>
        <el-input v-model="form.reason" type="textarea" :rows="3" maxlength="500" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="1000" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>
