<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import {
  createContentTemplate,
  deleteContentTemplate,
  listContentTemplates,
  updateContentTemplate,
  type ContentTemplate,
  type ContentTemplateInput,
} from '@modules/publishing/services/content-templates-api'
import { Dialog, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog'

const props = defineProps<{ isOpen: boolean }>()
const emit = defineEmits<{
  close: []
  apply: [template: ContentTemplate]
}>()

const { t } = useI18n()
const templates = ref<ContentTemplate[]>([])
const isLoading = ref(false)
const isSaving = ref(false)
const deletingTemplateId = ref<string | null>(null)
const error = ref<string | null>(null)
const isFormOpen = ref(false)
const editingTemplateId = ref<string | null>(null)
const pendingDeleteId = ref<string | null>(null)
const draft = ref<ContentTemplateInput>(emptyDraft())
const formTitle = computed(() =>
  editingTemplateId.value ? t('composer.contentTemplates.editTitle') : t('composer.contentTemplates.createTitle'),
)

function emptyDraft(): ContentTemplateInput {
  return { name: '', bodyText: '', callToAction: '', signature: '' }
}

function errorText(cause: unknown, fallbackKey: string): string {
  return cause instanceof Error && cause.message.trim() ? cause.message : t(fallbackKey)
}

function closeDialog(open: boolean) {
  if (!open) emit('close')
}

async function loadTemplates() {
  isLoading.value = true
  error.value = null
  try {
    templates.value = (await listContentTemplates()).templates
  } catch (cause) {
    error.value = errorText(cause, 'composer.contentTemplates.errors.load')
  } finally {
    isLoading.value = false
  }
}

function startCreate() {
  draft.value = emptyDraft()
  editingTemplateId.value = null
  pendingDeleteId.value = null
  isFormOpen.value = true
  error.value = null
}

function startEdit(template: ContentTemplate) {
  draft.value = {
    name: template.name,
    bodyText: template.bodyText,
    callToAction: template.callToAction ?? '',
    signature: template.signature ?? '',
  }
  editingTemplateId.value = template.id
  pendingDeleteId.value = null
  isFormOpen.value = true
  error.value = null
}

function cancelEdit() {
  isFormOpen.value = false
  editingTemplateId.value = null
  draft.value = emptyDraft()
}

async function saveTemplate() {
  const input = {
    name: draft.value.name.trim(),
    bodyText: draft.value.bodyText.trim(),
    callToAction: draft.value.callToAction.trim(),
    signature: draft.value.signature.trim(),
  }
  if (!input.name || !input.bodyText) return

  isSaving.value = true
  error.value = null
  const templateId = editingTemplateId.value
  try {
    const saved = templateId
      ? await updateContentTemplate(templateId, input)
      : await createContentTemplate(input)
    templates.value = templateId
      ? templates.value.map((template) => (template.id === templateId ? saved : template))
      : [...templates.value, saved]
    cancelEdit()
  } catch (cause) {
    error.value = errorText(cause, 'composer.contentTemplates.errors.save')
  } finally {
    isSaving.value = false
  }
}

async function confirmDelete(templateId: string) {
  deletingTemplateId.value = templateId
  error.value = null
  try {
    await deleteContentTemplate(templateId)
    templates.value = templates.value.filter((template) => template.id !== templateId)
    pendingDeleteId.value = null
    if (editingTemplateId.value === templateId) cancelEdit()
  } catch (cause) {
    error.value = errorText(cause, 'composer.contentTemplates.errors.delete')
  } finally {
    deletingTemplateId.value = null
  }
}

watch(
  () => props.isOpen,
  (isOpen) => {
    if (isOpen) void loadTemplates()
  },
  { immediate: true },
)
</script>

<template>
  <Dialog :open="isOpen" @update:open="closeDialog">
    <DialogContent class="max-h-[90vh] max-w-2xl overflow-y-auto" data-testid="content-template-manager">
      <DialogTitle>{{ t('composer.contentTemplates.title') }}</DialogTitle>
      <DialogDescription>{{ t('composer.contentTemplates.description') }}</DialogDescription>

      <p v-if="error" class="text-destructive" aria-live="assertive" data-testid="content-template-error">
        {{ error }}
      </p>

      <div class="flex justify-end">
        <button
          type="button"
          class="rounded-md border px-3 py-2"
          data-testid="content-template-create"
          :disabled="isSaving"
          @click="startCreate"
        >
          {{ t('composer.contentTemplates.newTemplate') }}
        </button>
      </div>

      <p v-if="isLoading" role="status">{{ t('composer.contentTemplates.loading') }}</p>
      <p v-else-if="templates.length === 0 && !error" class="text-muted-foreground">
        {{ t('composer.contentTemplates.empty') }}
      </p>
      <ul v-else-if="templates.length > 0" class="space-y-3" :aria-label="t('composer.contentTemplates.title')">
        <li
          v-for="template in templates"
          :key="template.id"
          class="rounded-md border p-3"
          :data-testid="`content-template-item-${template.id}`"
        >
          <div class="mb-2">
            <h3 class="font-medium">{{ template.name }}</h3>
            <p class="whitespace-pre-wrap text-sm text-muted-foreground">{{ template.bodyText }}</p>
          </div>
          <div class="flex flex-wrap gap-2">
            <button
              type="button"
              class="rounded-md border px-3 py-2"
              :data-testid="`content-template-use-${template.id}`"
              @click="emit('apply', template)"
            >
              {{ t('composer.contentTemplates.useTemplate') }}
            </button>
            <button
              type="button"
              class="rounded-md border px-3 py-2"
              :data-testid="`content-template-edit-${template.id}`"
              :disabled="isSaving || deletingTemplateId !== null"
              @click="startEdit(template)"
            >
              {{ t('composer.contentTemplates.edit') }}
            </button>
            <button
              type="button"
              class="rounded-md border px-3 py-2"
              :data-testid="`content-template-delete-${template.id}`"
              :disabled="isSaving || deletingTemplateId !== null"
              @click="pendingDeleteId = template.id"
            >
              {{ t('composer.contentTemplates.delete') }}
            </button>
            <template v-if="pendingDeleteId === template.id">
              <span>{{ t('composer.contentTemplates.confirmDelete') }}</span>
              <button
                type="button"
                class="rounded-md border px-3 py-2"
                data-testid="content-template-delete-confirm"
                :disabled="deletingTemplateId !== null"
                @click="confirmDelete(template.id)"
              >
                {{ t('composer.contentTemplates.confirm') }}
              </button>
              <button
                type="button"
                class="rounded-md border px-3 py-2"
                :disabled="deletingTemplateId !== null"
                @click="pendingDeleteId = null"
              >
                {{ t('composer.contentTemplates.cancel') }}
              </button>
            </template>
          </div>
        </li>
      </ul>

      <form v-if="isFormOpen" class="space-y-3 rounded-md border p-3" @submit.prevent="saveTemplate">
        <h3 class="font-medium">{{ formTitle }}</h3>
        <label class="block space-y-1">
          <span>{{ t('composer.contentTemplates.name') }}</span>
          <input
            v-model="draft.name"
            class="w-full rounded-md border px-3 py-2"
            data-testid="content-template-name"
            maxlength="255"
            required
          >
        </label>
        <label class="block space-y-1">
          <span>{{ t('composer.contentTemplates.body') }}</span>
          <textarea
            v-model="draft.bodyText"
            class="w-full rounded-md border px-3 py-2"
            data-testid="content-template-body"
            rows="5"
            required
          />
        </label>
        <label class="block space-y-1">
          <span>{{ t('composer.contentTemplates.callToAction') }}</span>
          <textarea
            v-model="draft.callToAction"
            class="w-full rounded-md border px-3 py-2"
            data-testid="content-template-cta"
            rows="2"
          />
        </label>
        <label class="block space-y-1">
          <span>{{ t('composer.contentTemplates.signature') }}</span>
          <textarea
            v-model="draft.signature"
            class="w-full rounded-md border px-3 py-2"
            data-testid="content-template-signature"
            rows="2"
          />
        </label>
        <div class="flex justify-end gap-2">
          <button type="button" class="rounded-md border px-3 py-2" :disabled="isSaving" @click="cancelEdit">
            {{ t('composer.contentTemplates.cancel') }}
          </button>
          <button
            type="submit"
            class="rounded-md border px-3 py-2"
            data-testid="content-template-save"
            :disabled="isSaving"
          >
            {{ isSaving ? t('composer.contentTemplates.saving') : t('composer.contentTemplates.save') }}
          </button>
        </div>
      </form>
    </DialogContent>
  </Dialog>
</template>