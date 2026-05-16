<template>
  <div>
    <h3><i class="bi bi-trophy"></i> Rating - Carga de Listas</h3>
    <p>Sube archivos XLSX para rating estándar, rápido y blitz.</p>

    <div class="row mb-4">
      <div v-for="type in types" :key="type.value" class="col-md-4 mb-3">
        <div class="card">
          <div class="card-header">{{ type.label }}</div>
          <div class="card-body">
            <input type="file" accept=".xlsx" class="form-control mb-2"
                   :ref="el => uploadFiles[type.value] = el" @change="e => uploadFile(type.value, e)">
            <div v-if="uploading[type.value]" class="progress">
              <div class="progress-bar progress-bar-striped progress-bar-animated" style="width:100%">Subiendo...</div>
            </div>
            <div v-if="message[type.value]" :class="'alert alert-' + (message[type.value].includes('Error') ? 'danger' : 'success') + ' mt-2'">
              {{ message[type.value] }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <hr>
    <h5>Descargar Listas</h5>
    <div class="btn-group">
      <button class="btn btn-outline-success" @click="download('STANDARD')"><i class="bi bi-download"></i> Estándar</button>
      <button class="btn btn-outline-success" @click="download('RAPID')"><i class="bi bi-download"></i> Rápido</button>
      <button class="btn btn-outline-success" @click="download('BLITZ')"><i class="bi bi-download"></i> Blitz</button>
    </div>

    <hr>
    <h5>Buscador Combinado</h5>
    <div class="input-group mb-3">
      <input v-model="query" class="form-control" placeholder="Buscar por nombre o ID..."
             @keyup.enter="search">
      <button class="btn btn-primary" @click="search"><i class="bi bi-search"></i> Buscar</button>
    </div>
    <div v-if="results.length" class="table-responsive">
      <table class="table table-sm table-bordered">
        <thead class="table-dark">
          <tr><th>ID</th><th>Nombre</th><th>Estándar Nat</th><th>Rápido Nat</th><th>Blitz Nat</th></tr>
        </thead>
        <tbody>
          <tr v-for="r in results" :key="r.idNo">
            <td>{{ r.idNo || '-' }}</td><td>{{ r.name }}</td>
            <td>{{ r.standard?.rtgNat ?? '-' }}</td>
            <td>{{ r.rapid?.rtgNat ?? '-' }}</td>
            <td>{{ r.blitz?.rtgNat ?? '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ratingsAPI } from '../services/api'
import { saveAs } from 'file-saver'

const types = [
  { value: 'STANDARD', label: 'Estándar' },
  { value: 'RAPID', label: 'Rápido' },
  { value: 'BLITZ', label: 'Blitz' }
]
const uploadFiles = ref({})
const uploading = reactive({ STANDARD: false, RAPID: false, BLITZ: false })
const message = reactive({ STANDARD: '', RAPID: '', BLITZ: '' })
const query = ref('')
const results = ref([])

const uploadFile = async (type, e) => {
  const file = e.target.files[0]
  if (!file) return
  uploading[type] = true
  message[type] = ''
  try {
    const res = await ratingsAPI.upload(file, type)
    message[type] = 'Subido: ' + res.data
  } catch (e) {
    message[type] = 'Error: ' + (e.response?.data || e.message)
  } finally {
    uploading[type] = false
    if (uploadFiles.value[type]) uploadFiles.value[type].value = ''
  }
}

const download = async (type) => {
  try {
    const res = await ratingsAPI.download(type)
    saveAs(res.data, `ratings_${type.toLowerCase()}.xlsx`)
  } catch (e) { console.error(e) }
}

const search = async () => {
  try {
    const res = await ratingsAPI.search(query.value)
    results.value = res.data
  } catch (e) { console.error(e) }
}
</script>
