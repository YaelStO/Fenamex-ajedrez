<template>
  <div>
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h3><i class="bi bi-building"></i> Clubes</h3>
      <button class="btn btn-primary" @click="showForm = true">
        <i class="bi bi-plus"></i> Nuevo Club
      </button>
    </div>

    <div v-if="showForm" class="card mb-4">
      <div class="card-header">Nuevo Club</div>
      <div class="card-body">
        <form @submit.prevent="createClub">
          <div class="row g-2">
            <div class="col-md-6">
              <input v-model="form.name" class="form-control" placeholder="Nombre del club" required>
            </div>
            <div class="col-md-6">
              <input v-model="form.location" class="form-control" placeholder="Ubicación">
            </div>
            <div class="col-md-4">
              <input v-model="form.email" class="form-control" placeholder="Email">
            </div>
            <div class="col-md-4">
              <input v-model="form.phone" class="form-control" placeholder="Teléfono">
            </div>
            <div class="col-md-4">
              <input v-model="form.state" class="form-control" placeholder="Estado">
            </div>
            <div class="col-md-6">
              <select v-model="form.associationId" class="form-select" required>
                <option value="">Seleccionar Asociación</option>
                <option v-for="a in associations" :key="a.id" :value="a.id">{{ a.name }}</option>
              </select>
            </div>
            <div class="col-12">
              <button type="submit" class="btn btn-success">Guardar</button>
              <button type="button" class="btn btn-secondary ms-2" @click="showForm = false">Cancelar</button>
            </div>
          </div>
        </form>
      </div>
    </div>

    <table class="table table-striped">
      <thead><tr><th>ID</th><th>Nombre</th><th>Ubicación</th><th>Asociación</th><th>Estado</th><th>Acción</th></tr></thead>
      <tbody>
        <tr v-for="c in clubs" :key="c.id">
          <td>{{ c.id }}</td>
          <td>{{ c.name }}</td>
          <td>{{ c.location || '-' }}</td>
          <td>{{ c.associationName || '-' }}</td>
          <td>{{ c.state || '-' }}</td>
          <td>
            <button class="btn btn-sm btn-danger" @click="deleteClub(c.id)">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { clubsAPI } from '../services/api'

const clubs = ref([])
const associations = ref([])
const showForm = ref(false)
const form = reactive({ name: '', location: '', email: '', phone: '', state: '', associationId: '' })

onMounted(async () => {
  try {
    const [cRes, aRes] = await Promise.all([clubsAPI.getAll(), clubsAPI.getAssociations()])
    clubs.value = cRes.data
    associations.value = aRes.data
  } catch (e) { console.error(e) }
})

const createClub = async () => {
  try {
    await clubsAPI.create(form)
    showForm.value = false
    Object.assign(form, { name: '', location: '', email: '', phone: '', state: '', associationId: '' })
    const res = await clubsAPI.getAll()
    clubs.value = res.data
  } catch (e) { alert('Error: ' + (e.response?.data || e.message)) }
}

const deleteClub = async (id) => {
  if (!confirm('¿Eliminar club?')) return
  await clubsAPI.delete(id)
  clubs.value = clubs.value.filter(c => c.id !== id)
}
</script>
