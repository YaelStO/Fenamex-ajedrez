<template>
  <div>
    <h2><i class="bi bi-people"></i> Afiliados</h2>
    <p>Busca jugadores afiliados por nombre, ID FENAMAC, ID FIDE o CURP.</p>

    <div class="row mb-3">
      <div class="col-md-8">
        <div class="input-group">
          <input v-model="query" class="form-control" placeholder="Nombre, ID FENAMAC, ID FIDE o CURP..."
                 @keyup.enter="search">
          <button class="btn btn-primary" @click="search"><i class="bi bi-search"></i> Buscar</button>
        </div>
      </div>
    </div>

    <div v-if="loading" class="text-center"><div class="spinner-border"></div></div>

    <div v-else-if="members.length" class="row">
      <div v-for="m in members" :key="m.id" class="col-md-6 col-lg-4 mb-3">
        <div class="card h-100">
          <div class="card-body">
            <div class="d-flex align-items-center mb-3">
              <div class="flex-shrink-0">
                <div v-if="m.photoUrl" class="rounded-circle bg-secondary"
                     style="width:60px;height:60px;background-image:url(m.photoUrl);background-size:cover;">
                </div>
                <div v-else class="rounded-circle bg-secondary d-flex align-items-center justify-content-center"
                     style="width:60px;height:60px;">
                  <i class="bi bi-person text-white fs-3"></i>
                </div>
              </div>
              <div class="flex-grow-1 ms-3">
                <h6 class="mb-0">{{ m.names }} {{ m.paterno }} {{ m.materno || '' }}</h6>
                <small class="text-muted">
                  {{ m.fenamacId ? 'FENAMAC: ' + m.fenamacId : '' }}
                  {{ m.fideId ? ' | FIDE: ' + m.fideId : '' }}
                </small>
              </div>
            </div>
            <p class="mb-1"><i class="bi bi-geo-alt"></i> {{ m.state || 'N/A' }}</p>
            <p class="mb-1"><i class="bi bi-trophy"></i> {{ m.jugadorTitle || 'Sin título' }}</p>
            <div class="d-flex gap-2">
              <router-link :to="`/affiliates/${m.id}`" class="btn btn-sm btn-outline-info">
                <i class="bi bi-eye"></i> Ver credencial
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else-if="searched" class="alert alert-info">
      No se encontraron afiliados para "{{ query }}".
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { membersAPI } from '../services/api'

const query = ref('')
const members = ref([])
const loading = ref(false)
const searched = ref(false)

const search = async () => {
  if (!query.value.trim()) return
  loading.value = true
  searched.value = true
  try {
    const res = await membersAPI.search(query.value)
    members.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>
