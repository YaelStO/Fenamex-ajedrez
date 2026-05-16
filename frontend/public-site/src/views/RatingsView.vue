<template>
  <div>
    <h2><i class="bi bi-trophy"></i> Rating</h2>
    <p>Busca jugadores por nombre, ID FENAMAC o ID FIDE. Los resultados combinan rating estándar, rápido y blitz.</p>

    <div class="row mb-3">
      <div class="col-md-8">
        <div class="input-group">
          <input v-model="query" class="form-control" placeholder="Nombre, ID FENAMAC o ID FIDE..."
                 @keyup.enter="search">
          <button class="btn btn-primary" @click="search"><i class="bi bi-search"></i> Buscar</button>
        </div>
      </div>
      <div class="col-md-4 text-end">
        <div class="btn-group">
          <button class="btn btn-outline-success" @click="downloadXls('STANDARD')">
            <i class="bi bi-download"></i> Estándar
          </button>
          <button class="btn btn-outline-success" @click="downloadXls('RAPID')">
            <i class="bi bi-download"></i> Rápido
          </button>
          <button class="btn btn-outline-success" @click="downloadXls('BLITZ')">
            <i class="bi bi-download"></i> Blitz
          </button>
        </div>
      </div>
    </div>

    <div v-if="loading" class="text-center"><div class="spinner-border"></div></div>

    <div v-else-if="results.length" class="table-responsive">
      <table class="table table-striped table-hover">
        <thead class="table-dark">
          <tr>
            <th>ID</th>
            <th>FIDE ID</th>
            <th>Nombre</th>
            <th>Fed</th>
            <th>Estándar</th>
            <th>Rápido</th>
            <th>Blitz</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in results" :key="r.idNo || r.name">
            <td>{{ r.idNo || '-' }}</td>
            <td>{{ r.fideNo || '-' }}</td>
            <td>{{ r.name }}</td>
            <td>{{ r.fed || '-' }}</td>
            <td :class="ratingClass(r.standard?.rtgNat)">{{ r.standard?.rtgNat ?? '-' }}</td>
            <td :class="ratingClass(r.rapid?.rtgNat)">{{ r.rapid?.rtgNat ?? '-' }}</td>
            <td :class="ratingClass(r.blitz?.rtgNat)">{{ r.blitz?.rtgNat ?? '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-else-if="searched" class="alert alert-info">
      No se encontraron resultados para "{{ query }}".
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ratingsAPI } from '../services/api'
import { saveAs } from 'file-saver'

const query = ref('')
const results = ref([])
const loading = ref(false)
const searched = ref(false)

const search = async () => {
  if (!query.value.trim()) return
  loading.value = true
  searched.value = true
  try {
    const res = await ratingsAPI.search(query.value)
    results.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const downloadXls = async (type) => {
  try {
    const res = await ratingsAPI.download(type)
    saveAs(res.data, `ratings_${type.toLowerCase()}.xlsx`)
  } catch (e) {
    console.error(e)
  }
}

const ratingClass = (val) => {
  if (!val) return ''
  if (val >= 2200) return 'text-success fw-bold'
  if (val >= 1800) return 'text-primary'
  return ''
}
</script>
