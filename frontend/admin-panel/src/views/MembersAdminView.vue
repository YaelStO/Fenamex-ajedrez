<template>
  <div>
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h3><i class="bi bi-people"></i> Afiliados</h3>
      <router-link to="/admin/members/new" class="btn btn-primary">
        <i class="bi bi-plus"></i> Nuevo Afiliado
      </router-link>
    </div>

    <div class="input-group mb-3">
      <input v-model="query" class="form-control" placeholder="Buscar..."
             @keyup.enter="search">
      <button class="btn btn-outline-secondary" @click="search"><i class="bi bi-search"></i></button>
    </div>

    <table class="table table-striped">
      <thead><tr>
        <th>ID</th><th>FENAMAC</th><th>FIDE</th><th>Nombre</th><th>Club</th><th>Validado</th><th>Acciones</th>
      </tr></thead>
      <tbody>
        <tr v-for="m in members" :key="m.id">
          <td>{{ m.id }}</td>
          <td>{{ m.fenamacId || '-' }}</td>
          <td>{{ m.fideId || '-' }}</td>
          <td>{{ m.names }} {{ m.paterno }} {{ m.materno || '' }}</td>
          <td>{{ m.clubName || '-' }}</td>
          <td><span :class="'badge bg-' + (m.validated ? 'success' : 'warning')">{{ m.validated ? 'Sí' : 'No' }}</span></td>
          <td>
            <router-link :to="`/admin/members/${m.id}/edit`" class="btn btn-sm btn-warning me-1">
              <i class="bi bi-pencil"></i>
            </router-link>
            <button class="btn btn-sm btn-danger" @click="deleteMember(m.id)">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { membersAPI } from '../services/api'

const members = ref([])
const query = ref('')

onMounted(async () => {
  try {
    const res = await membersAPI.getAll()
    members.value = res.data
  } catch (e) { console.error(e) }
})

const search = async () => {
  if (!query.value) {
    const res = await membersAPI.getAll()
    members.value = res.data
    return
  }
  try {
    const res = await membersAPI.search(query.value)
    members.value = res.data
  } catch (e) { console.error(e) }
}

const deleteMember = async (id) => {
  if (!confirm('¿Eliminar afiliado?')) return
  await membersAPI.delete(id)
  members.value = members.value.filter(m => m.id !== id)
}
</script>
