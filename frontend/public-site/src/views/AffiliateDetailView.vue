<template>
  <div>
    <router-link to="/affiliates" class="btn btn-outline-secondary mb-3">&larr; Volver</router-link>
    <div v-if="loading" class="text-center"><div class="spinner-border"></div></div>
    <div v-else-if="member" class="row">
      <div class="col-md-6">
        <div class="card">
          <div class="card-header"><h4>Credencial de Afiliado</h4></div>
          <div class="card-body text-center">
            <div v-if="member.photoUrl" class="mb-3">
              <img :src="member.photoUrl" class="rounded-circle" style="width:120px;height:120px;object-fit:cover;">
            </div>
            <div v-else class="mb-3">
              <div class="rounded-circle bg-secondary d-inline-flex align-items-center justify-content-center"
                   style="width:120px;height:120px;">
                <i class="bi bi-person text-white display-4"></i>
              </div>
            </div>
            <h5>{{ member.names }} {{ member.paterno }} {{ member.materno || '' }}</h5>
            <p class="mb-1"><strong>FENAMAC ID:</strong> {{ member.fenamacId || 'N/A' }}</p>
            <p class="mb-1"><strong>FIDE ID:</strong> {{ member.fideId || 'N/A' }}</p>
            <p class="mb-1"><strong>Club:</strong> {{ member.clubName || 'N/A' }}</p>
            <p class="mb-1"><strong>Estado:</strong> {{ member.state || 'N/A' }}</p>
            <p class="mb-1"><strong>Título Árbitro:</strong> {{ member.arbitroTitle || 'N/A' }}</p>
            <p class="mb-1"><strong>Título Jugador:</strong> {{ member.jugadorTitle || 'N/A' }}</p>
            <button class="btn btn-success mt-3" @click="downloadPdf">
              <i class="bi bi-download"></i> Descargar Credencial PDF
            </button>
          </div>
        </div>
      </div>
      <div class="col-md-6">
        <div v-if="ratingData" class="card">
          <div class="card-header"><h5>Rating</h5></div>
          <div class="card-body">
            <table class="table table-sm">
              <thead><tr><th>Ritmo</th><th>Nacional</th><th>Internacional</th></tr></thead>
              <tbody>
                <tr v-if="ratingData.standard">
                  <td>Estándar</td>
                  <td>{{ ratingData.standard.rtgNat || '-' }}</td>
                  <td>{{ ratingData.standard.rtgInt || '-' }}</td>
                </tr>
                <tr v-if="ratingData.rapid">
                  <td>Rápido</td>
                  <td>{{ ratingData.rapid.rtgNat || '-' }}</td>
                  <td>{{ ratingData.rapid.rtgInt || '-' }}</td>
                </tr>
                <tr v-if="ratingData.blitz">
                  <td>Blitz</td>
                  <td>{{ ratingData.blitz.rtgNat || '-' }}</td>
                  <td>{{ ratingData.blitz.rtgInt || '-' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="alert alert-warning">Afiliado no encontrado.</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { membersAPI, ratingsAPI } from '../services/api'
import { saveAs } from 'file-saver'

const route = useRoute()
const member = ref(null)
const ratingData = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const mRes = await membersAPI.getById(route.params.id)
    member.value = mRes.data
    const rRes = await ratingsAPI.search(member.value.fenamacId || member.value.names)
    if (rRes.data.length) ratingData.value = rRes.data[0]
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

const downloadPdf = async () => {
  try {
    const res = await membersAPI.getCredential(route.params.id)
    saveAs(res.data, `credencial_${member.value.fenamacId || member.value.id}.pdf`)
  } catch (e) {
    console.error(e)
  }
}
</script>
