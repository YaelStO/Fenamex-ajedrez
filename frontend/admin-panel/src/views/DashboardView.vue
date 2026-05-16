<template>
  <div>
    <h2><i class="bi bi-speedometer2"></i> Dashboard</h2>
    <hr>
    <div class="row">
      <div class="col-md-3 mb-3">
        <div class="card bg-primary text-white">
          <div class="card-body text-center">
            <i class="bi bi-newspaper display-4"></i>
            <h5>{{ stats.posts }}</h5>
            <p>Publicaciones</p>
          </div>
        </div>
      </div>
      <div class="col-md-3 mb-3">
        <div class="card bg-success text-white">
          <div class="card-body text-center">
            <i class="bi bi-people display-4"></i>
            <h5>{{ stats.members }}</h5>
            <p>Afiliados</p>
          </div>
        </div>
      </div>
      <div class="col-md-3 mb-3">
        <div class="card bg-warning text-white">
          <div class="card-body text-center">
            <i class="bi bi-hourglass-split display-4"></i>
            <h5>{{ stats.pending }}</h5>
            <p>Pendientes</p>
          </div>
        </div>
      </div>
      <div class="col-md-3 mb-3">
        <div class="card bg-info text-white">
          <div class="card-body text-center">
            <i class="bi bi-building display-4"></i>
            <h5>{{ stats.clubs }}</h5>
            <p>Clubes</p>
          </div>
        </div>
      </div>
    </div>
    <div class="alert alert-info">
      Bienvenido, {{ authStore.user?.username }}. Rol: {{ authStore.user?.role }}
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { postsAPI, membersAPI, clubsAPI } from '../services/api'

const authStore = useAuthStore()
const stats = reactive({ posts: 0, members: 0, pending: 0, clubs: 0 })

onMounted(async () => {
  try {
    const [posts, members, pending, clubs] = await Promise.all([
      postsAPI.getAll(), membersAPI.getAll(), membersAPI.getPending(), clubsAPI.getAll()
    ])
    stats.posts = posts.data.length
    stats.members = members.data.length
    stats.pending = pending.data.length
    stats.clubs = clubs.data.length
  } catch (e) { console.error(e) }
})
</script>
