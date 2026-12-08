<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { X } from '@lucide/vue'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogTitle,
} from '@/components/ui/dialog'
import { Button } from '@profiletailors/vue-ui/shell/button'

interface Props {
  open: boolean
  isCreating?: boolean
  errorMessage?: string | null
}

const props = withDefaults(defineProps<Props>(), {
  isCreating: false,
  errorMessage: null,
})

const emit = defineEmits<{
  (e: 'update:open', value: boolean): void
  (e: 'create', name: string): void
  (e: 'close-auto-focus', event: Event): void
}>()

const { t } = useI18n()

const MAX_WORKSPACE_NAME_LENGTH = 255
const ERROR_ID = 'create-workspace-error'

const inputRef = ref<HTMLInputElement | null>(null)
const nameInput = ref('')
const validationError = ref<string | null>(null)

const displayedError = computed(() => validationError.value ?? props.errorMessage)

watch(
  () => props.open,
  (isOpen) => {
    if (isOpen) {
      nameInput.value = ''
      validationError.value = null
    }
  },
)

function closeModal() {
  if (props.isCreating) return
  emit('update:open', false)
}

async function showNameValidationError(message: string) {
  validationError.value = message
  await nextTick()
  inputRef.value?.focus()
}

async function submit() {
  const trimmed = nameInput.value.trim()
  if (!trimmed) {
    await showNameValidationError(t('workspace.workspaceNameRequired'))
    return
  }
  if (trimmed.length > MAX_WORKSPACE_NAME_LENGTH) {
    await showNameValidationError(t('workspace.workspaceNameTooLong'))
    return
  }
  validationError.value = null
  emit('create', trimmed)
}
</script>

<template>
  <Dialog :open="open" @update:open="(v) => !isCreating && emit('update:open', v)">
    <DialogContent
      class="sm:max-w-md"
      :show-close-button="false"
      @close-auto-focus="(event: Event) => emit('close-auto-focus', event)"
    >
      <div class="flex items-start justify-between gap-4">
        <div>
          <DialogTitle class="text-base font-medium text-text-display">
            {{ t('workspace.createModalTitle') }}
          </DialogTitle>
          <DialogDescription class="mt-1 text-xs leading-5 text-text-secondary">
            {{ t('workspace.createModalDesc') }}
          </DialogDescription>
        </div>
        <button
          type="button"
          class="rounded-full p-1.5 text-text-secondary transition-colors hover:bg-bg-primary hover:text-text-display focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-text-display"
          :aria-label="t('common.close')"
          :disabled="isCreating"
          @click="closeModal"
        >
          <X class="size-4" />
        </button>
      </div>

      <form class="space-y-4" @submit.prevent="submit">
        <div>
          <label
            for="create-workspace-name"
            class="mb-1.5 block text-xs font-medium text-text-secondary"
          >
            {{ t('workspace.namePlaceholder') }}
          </label>
          <input
            id="create-workspace-name"
            ref="inputRef"
            v-model="nameInput"
            type="text"
            :maxlength="MAX_WORKSPACE_NAME_LENGTH"
            :placeholder="t('workspace.namePlaceholder')"
            :disabled="isCreating"
            :aria-invalid="displayedError ? 'true' : undefined"
            :aria-describedby="displayedError ? ERROR_ID : undefined"
            data-testid="create-workspace-name-input"
            @input="validationError = null"
            class="w-full rounded-xl border border-border-visible bg-bg-primary px-3 py-2 text-sm text-text-display placeholder:text-text-secondary/60 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-text-display"
          >
        </div>

        <p v-if="displayedError" :id="ERROR_ID" role="alert" class="text-sm text-error">
          {{ displayedError }}
        </p>

        <div class="flex justify-end gap-2 border-t border-border-subtle pt-4">
          <Button
            type="button"
            variant="outline"
            size="sm"
            :disabled="isCreating"
            @click="closeModal"
          >
            {{ t('workspace.cancel') }}
          </Button>
          <Button
            type="submit"
            size="sm"
            :disabled="isCreating"
            data-testid="create-workspace-submit"
          >
            {{ isCreating ? t('workspace.creating') : t('workspace.create') }}
          </Button>
        </div>
      </form>
    </DialogContent>
  </Dialog>
</template>
