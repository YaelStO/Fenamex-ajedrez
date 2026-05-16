<template>
  <div>
    <h3><i class="bi bi-check-circle"></i> Validar Afiliaciones</h3>
    <p>Afiliados pendientes de validación por el administrador.</p>

    <table class="table table-striped" v-if="pending.length">
      <thead><tr>
        <th>ID</th><th>FENAMAC</th><th>Nombre</th><th>Email</th><th>Estado</th><th>Acción</th>
      </tr></thead>
      <tbody>
        <tr v-for="m in pending" :key="m.id">
          <td>{{ m.id }}</td>
          <td>{{ m.fenamacId || '-' }}</td>
          <td>{{ m.names }} {{ m.paterno }}</td>
          <td>{{ m.email || '-' }}</td>
          <td>{{ m.state || '-' }}</td>
          <td>
            <button class="btn btn-sm btn-success" @click="validate(m.id)">
              <i class="bi bi-check-lg"></i> Validar
            </button>
          </td>
        </tr>
      </tbody>
    </table>
    <div v-else class="alert alert-success">
      <i class="bi bi-check-all"></i> No hay afiliados pendientes de validación.
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { membersAPI } from '../services/api'

const pending = ref([])

onMounted(async () => {
  try {
    const res = await membersAPI.getPending()
    pending.value = res.data
  } catch (e) { console.error(e) }
})

const validate = async (id) => {
  try {
    await membersAPI.validate(id)
    pending.value = pending.value.filter(m => m.id !== id)
  } catch (e) { console.error(e) }
}
</script>
