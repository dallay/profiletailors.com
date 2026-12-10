<script setup lang="ts">
import { ref, watch } from 'vue'
import { Check, Link2, MessageSquare, Trash2 } from '@lucide/vue'
import {
  addReviewComment,
  createPublicPreviewLink,
  listReviewComments,
  revokePublicPreviewLink,
  setReviewCommentResolved,
  type CreatedPreviewLink,
  type ReviewComment,
} from '@modules/publishing/services/publication-review-api'

const props = defineProps<{
  publicationId: string
}>()

const comments = ref<ReviewComment[]>([])
const newComment = ref('')
const activePreviewLink = ref<CreatedPreviewLink | null>(null)
const isSubmitting = ref(false)

async function loadComments() {
  comments.value = await listReviewComments(props.publicationId).catch(() => [])
}

async function handleAddComment() {
  const body = newComment.value.trim()
  if (!body || isSubmitting.value) return
  isSubmitting.value = true
  try {
    const created = await addReviewComment(props.publicationId, body)
    comments.value = [...comments.value, created]
    newComment.value = ''
  } finally {
    isSubmitting.value = false
  }
}

async function handleToggleResolved(comment: ReviewComment) {
  const updated = await setReviewCommentResolved(
    props.publicationId,
    comment.id,
    !comment.resolved,
  )
  comments.value = comments.value.map((item) => (item.id === updated.id ? updated : item))
}

async function handleCreatePreviewLink() {
  activePreviewLink.value = await createPublicPreviewLink(props.publicationId)
}

async function handleRevokePreviewLink() {
  if (!activePreviewLink.value) return
  await revokePublicPreviewLink(props.publicationId, activePreviewLink.value.id)
  activePreviewLink.value = null
}

watch(
  () => props.publicationId,
  () => {
    activePreviewLink.value = null
    loadComments().catch(() => undefined)
  },
  { immediate: true },
)
</script>

<template>
  <div data-testid="publication-review-panel" class="space-y-4 border-t border-border-subtle pt-4">
    <div class="flex flex-wrap items-center justify-between gap-2">
      <div class="flex items-center gap-2 text-xs font-semibold text-text-display">
        <MessageSquare class="size-3.5 text-text-secondary" />
        <span>Review & Share</span>
      </div>

      <div class="flex items-center gap-2">
        <button
          type="button"
          data-testid="create-preview-link-btn"
          class="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-bg-primary px-2.5 py-1 text-xs font-medium text-text-display hover:border-text-display cursor-pointer"
          @click="handleCreatePreviewLink"
        >
          <Link2 class="size-3.5" />
          <span>Share preview link</span>
        </button>
      </div>
    </div>

    <div
      v-if="activePreviewLink"
      data-testid="active-preview-link-box"
      class="flex items-center justify-between gap-2 rounded-lg border border-border-subtle bg-bg-primary/60 px-3 py-2 text-xs"
    >
      <a
        :href="`/p/${activePreviewLink.token}`"
        target="_blank"
        rel="noopener noreferrer"
        class="truncate font-mono text-primary-400 hover:underline"
      >
        /p/{{ activePreviewLink.token }}
      </a>
      <button
        type="button"
        data-testid="revoke-preview-link-btn"
        aria-label="Revoke preview link"
        class="text-text-muted hover:text-red-400 cursor-pointer shrink-0"
        @click="handleRevokePreviewLink"
      >
        <Trash2 class="size-3.5" />
      </button>
    </div>

    <div class="space-y-2">
      <div
        v-for="comment in comments"
        :key="comment.id"
        :data-testid="`review-comment-${comment.id}`"
        class="flex items-start justify-between gap-2 rounded-lg border border-border-subtle bg-bg-primary/40 p-2.5 text-xs"
      >
        <p :class="comment.resolved ? 'line-through text-text-muted' : 'text-text-body'">
          {{ comment.bodyText }}
        </p>
        <button
          type="button"
          :aria-pressed="comment.resolved"
          :data-testid="`resolve-comment-${comment.id}`"
          class="inline-flex items-center gap-1 rounded border border-border-subtle px-2 py-0.5 text-[11px] text-text-secondary hover:text-text-display cursor-pointer shrink-0"
          @click="handleToggleResolved(comment)"
        >
          <Check class="size-3" />
          <span>{{ comment.resolved ? 'Resolved' : 'Resolve' }}</span>
        </button>
      </div>

      <div class="flex items-center gap-2">
        <label :for="`review-comment-input-${publicationId}`" class="sr-only">
          Add review comment
        </label>
        <input
          :id="`review-comment-input-${publicationId}`"
          v-model="newComment"
          data-testid="review-comment-input"
          type="text"
          placeholder="Add an internal review note..."
          class="flex-1 rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          @keydown.enter.prevent="handleAddComment"
        />
        <button
          type="button"
          data-testid="review-comment-submit"
          :disabled="isSubmitting"
          class="rounded-lg bg-primary-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-primary-500 disabled:opacity-50 cursor-pointer"
          @click="handleAddComment"
        >
          Comment
        </button>
      </div>
    </div>
  </div>
</template>
