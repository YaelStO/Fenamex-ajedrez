<template>
  <div id="app">
    <div v-if="!authStore.isAuthenticated" class="container mt-5">
      <router-view />
    </div>
    <div v-else class="d-flex" style="min-height:100vh;">
      <div class="bg-dark text-white p-3" style="width:250px;">
        <h5 class="mb-4"><i class="bi bi-chess-queen"></i> FEMEXAJEDREZ</h5>
        <p class="small text-muted">Panel de {{ roleLabel }}</p>
        <hr>
        <ul class="nav flex-column">
          <li class="nav-item">
            <router-link to="/admin/dashboard" class="nav-link text-white">
              <i class="bi bi-speedometer2"></i> Dashboard
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/admin/posts" class="nav-link text-white">
              <i class="bi bi-newspaper"></i> Publicaciones
            </router-link>
          </li>
          <li class="nav-item" v-if="isAdmin">
            <router-link to="/admin/ratings" class="nav-link text-white">
              <i class="bi bi-trophy"></i> Rating
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/admin/members" class="nav-link text-white">
              <i class="bi bi-people"></i> Afiliados
            </router-link>
          </li>
          <li class="nav-item" v-if="isAdmin">
            <router-link to="/admin/validate" class="nav-link text-white">
              <i class="bi bi-check-circle"></i> Validar
            </router-link>
          </li>
          <li class="nav-item" v-if="isAdmin || isAssociation">
            <router-link to="/admin/clubs" class="nav-link text-white">
              <i class="bi bi-building"></i> Clubes
            </router-link>
          </li>
          <li class="nav-item" v-if="isAdmin">
            <router-link to="/admin/associations" class="nav-link text-white">
              <i class="bi bi-diagram-3"></i> Asociaciones
            </router-link>
          </li>
          <hr>
          <li class="nav-item">
            <a class="nav-link text-white" href="#" @click.prevent="logout">
              <i class="bi bi-box-arrow-right"></i> Cerrar Sesión
            </a>
          </li>
        </ul>
      </div>
      <div class="flex-grow-1 p-4">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from './stores/auth'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()

const roleLabel = computed(() => {
  const labels = { ROLE_ADMIN: 'Administrador', ROLE_ASSOCIATION: 'Asociación', ROLE_CLUB: 'Club' }
  return labels[authStore.user?.role] || 'Usuario'
})

const isAdmin = computed(() => authStore.user?.role === 'ROLE_ADMIN')
const isAssociation = computed(() => authStore.user?.role === 'ROLE_ASSOCIATION')

const logout = () => {
  authStore.logout()
  router.push('/admin/login')
}
</script>
