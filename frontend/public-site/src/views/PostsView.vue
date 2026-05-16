<template>
  <div>
    <h2><i class="bi bi-newspaper"></i> Publicaciones</h2>
    <hr>
    <div v-if="loading" class="text-center"><div class="spinner-border"></div></div>
    <div v-else>
      <div v-for="post in posts" :key="post.id" class="card mb-3">
        <div class="card-body">
          <h5 class="card-title">{{ post.title }}</h5>
          <p class="card-text text-muted">
            <small><i class="bi bi-calendar"></i> {{ formatDate(post.createdAt) }}</small>
          </p>
          <p class="card-text">{{ truncate(post.description, 200) }}</p>
          <div v-if="post.files && post.files.length" class="mb-2">
            <span v-for="f in post.files" :key="f.id" class="me-2">
              <i v-if="f.fileType?.includes('image')" class="bi bi-image text-primary"></i>
              <i v-else class="bi bi-file-pdf text-danger"></i>
              {{ f.fileName }}
            </span>
          </div>
          <router-link :to="`/posts/${post.id}`" class="btn btn-sm btn-primary">Leer más</router-link>
        </div>
      </div>
      <div v-if="!posts.length" class="alert alert-info">No hay publicaciones disponibles.</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { postsAPI } from '../services/api'

const posts = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await postsAPI.getPublished()
    posts.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

const formatDate = (d) => new Date(d).toLocaleDateString('es-MX', {
  year: 'numeric', month: 'long', day: 'numeric'
})
const truncate = (text, len) => text && text.length > len ? text.substring(0, len) + '...' : text
</script>
