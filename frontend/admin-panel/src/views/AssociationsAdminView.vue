<template>
  <div>
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h3><i class="bi bi-diagram-3"></i> Asociaciones</h3>
      <button class="btn btn-primary" @click="showForm = true">
        <i class="bi bi-plus"></i> Nueva
      </button>
    </div>

    <div v-if="showForm" class="card mb-4">
      <div class="card-header">Nueva Asociación</div>
      <div class="card-body">
        <form @submit.prevent="createAssociation">
          <div class="row g-2">
            <div class="col-md-6">
              <input v-model="form.name" class="form-control" placeholder="Nombre" required>
            </div>
            <div class="col-md-4">
              <input v-model="form.state" class="form-control" placeholder="Estado">
            </div>
            <div class="col-md-4">
              <input v-model="form.email" class="form-control" placeholder="Email">
            </div>
            <div class="col-md-4">
              <input v-model="form.phone" class="form-control" placeholder="Teléfono">
            </div>
            <div class="col-md-12">
              <textarea v-model="form.address" class="form-control" placeholder="Dirección" rows="2"></textarea>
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
      <thead><tr><th>ID</th><th>Nombre</th><th>Estado</th><th>Email</th><th>Teléfono</th></tr></thead>
      <tbody>
        <tr v-for="a in associations" :key="a.id">
          <td>{{ a.id }}</td>
          <td>{{ a.name }}</td>
          <td>{{ a.state || '-' }}</td>
          <td>{{ a.email || '-' }}</td>
          <td>{{ a.phone || '-' }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { clubsAPI } from '../services/api'

const associations = ref([])
const showForm = ref(false)
const form = reactive({ name: '', state: '', email: '', phone: '', address: '' })

onMounted(async () => {
  try {
    const res = await clubsAPI.getAssociations()
    associations.value = res.data
  } catch (e) { console.error(e) }
})

const createAssociation = async () => {
  try {
    await clubsAPI.createAssociation(form)
    showForm.value = false
    Object.assign(form, { name: '', state: '', email: '', phone: '', address: '' })
    const res = await clubsAPI.getAssociations()
    associations.value = res.data
  } catch (e) { alert('Error: ' + (e.response?.data || e.message)) }
}
</script>
