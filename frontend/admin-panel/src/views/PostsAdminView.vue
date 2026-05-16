<template>
  <div>
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h3><i class="bi bi-newspaper"></i> Publicaciones</h3>
      <button class="btn btn-primary" @click="showForm = true; editing = null">
        <i class="bi bi-plus"></i> Nueva
      </button>
    </div>

    <div v-if="showForm" class="card mb-4">
      <div class="card-header">{{ editing ? 'Editar' : 'Nueva' }} Publicación</div>
      <div class="card-body">
        <form @submit.prevent="savePost">
          <div class="mb-3">
            <label class="form-label">Título</label>
            <input v-model="form.title" class="form-control" required>
          </div>
          <div class="mb-3">
            <label class="form-label">Descripción</label>
            <textarea v-model="form.description" class="form-control" rows="5"></textarea>
          </div>
          <div class="mb-3 form-check">
            <input v-model="form.published" type="checkbox" class="form-check-input" id="pub">
            <label class="form-check-label" for="pub">Publicado</label>
          </div>
          <div class="mb-3">
            <label class="form-label">Archivos (imágenes/PDF)</label>
            <input type="file" multiple class="form-control" @change="onFileChange">
          </div>
          <button type="submit" class="btn btn-success">Guardar</button>
          <button type="button" class="btn btn-secondary ms-2" @click="showForm = false">Cancelar</button>
        </form>
      </div>
    </div>

    <table class="table table-striped">
      <thead><tr><th>ID</th><th>Título</th><th>Fecha</th><th>Estado</th><th>Acciones</th></tr></thead>
      <tbody>
        <tr v-for="p in posts" :key="p.id">
          <td>{{ p.id }}</td>
          <td>{{ p.title }}</td>
          <td>{{ formatDate(p.createdAt) }}</td>
          <td><span :class="'badge bg-' + (p.published ? 'success' : 'warning')">{{ p.published ? 'Publicado' : 'Borrador' }}</span></td>
          <td>
            <button class="btn btn-sm btn-warning me-1" @click="editPost(p)"><i class="bi bi-pencil"></i></button>
            <button class="btn btn-sm btn-danger" @click="deletePost(p.id)"><i class="bi bi-trash"></i></button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { postsAPI } from '../services/api'

const posts = ref([])
const showForm = ref(false)
const editing = ref(null)
const form = reactive({ title: '', description: '', published: false })
const files = ref([])

onMounted(async () => {
  try {
    const res = await postsAPI.getAll()
    posts.value = res.data
  } catch (e) { console.error(e) }
})

const onFileChange = (e) => files.value = e.target.files

const savePost = async () => {
  const fd = new FormData()
  fd.append('title', form.title)
  fd.append('description', form.description)
  fd.append('published', form.published)
  for (const f of files.value) fd.append('files', f)

  try {
    if (editing.value) {
      await postsAPI.update(editing.value, fd)
    } else {
      await postsAPI.create(fd)
    }
    showForm.value = false
    editing.value = null
    const res = await postsAPI.getAll()
    posts.value = res.data
  } catch (e) { console.error(e) }
}

const editPost = (post) => {
  editing.value = post.id
  form.title = post.title
  form.description = post.description
  form.published = post.published
  showForm.value = true
}

const deletePost = async (id) => {
  if (!confirm('¿Eliminar publicación?')) return
  await postsAPI.delete(id)
  posts.value = posts.value.filter(p => p.id !== id)
}

const formatDate = (d) => new Date(d).toLocaleDateString('es-MX')
</script>
