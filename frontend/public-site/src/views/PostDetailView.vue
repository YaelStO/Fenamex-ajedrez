<template>
  <div>
    <router-link to="/posts" class="btn btn-outline-secondary mb-3">&larr; Volver</router-link>
    <div v-if="loading" class="text-center"><div class="spinner-border"></div></div>
    <div v-else-if="post">
      <h2>{{ post.title }}</h2>
      <p class="text-muted"><i class="bi bi-calendar"></i> {{ formatDate(post.createdAt) }}</p>
      <hr>
      <div v-html="post.description" class="mb-4"></div>
      <div v-if="post.files && post.files.length" class="row">
        <div v-for="f in post.files" :key="f.id" class="col-md-4 mb-3">
          <div v-if="f.fileType?.includes('image')" class="card">
            <img :src="f.fileUrl" class="card-img-top" :alt="f.fileName">
          </div>
          <div v-else class="card">
            <div class="card-body">
              <i class="bi bi-file-pdf display-4 text-danger"></i>
              <h6>{{ f.fileName }}</h6>
              <a :href="f.fileUrl" target="_blank" class="btn btn-sm btn-danger">
                <i class="bi bi-download"></i> Descargar PDF
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="alert alert-warning">Publicación no encontrada.</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { postsAPI } from '../services/api'

const route = useRoute()
const post = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await postsAPI.getById(route.params.id)
    post.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

const formatDate = (d) => new Date(d).toLocaleDateString('es-MX', {
  year: 'numeric', month: 'long', day: 'numeric'
})
</script>
