<template>
  <div id="app">
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
      <div class="container">
        <router-link class="navbar-brand" to="/">
          <i class="bi bi-chess-queen"></i> FEMEXAJEDREZ
        </router-link>
        <button class="navbar-toggler" type="button" @click="showMenu = !showMenu">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div :class="['collapse', 'navbar-collapse', { show: showMenu }]">
          <ul class="navbar-nav me-auto">
            <li class="nav-item"><router-link class="nav-link" to="/">Inicio</router-link></li>
            <li class="nav-item"><router-link class="nav-link" to="/posts">Publicaciones</router-link></li>
            <li class="nav-item"><router-link class="nav-link" to="/ratings">Rating</router-link></li>
            <li class="nav-item"><router-link class="nav-link" to="/affiliates">Afiliados</router-link></li>
          </ul>
          <ul class="navbar-nav">
            <li class="nav-item">
              <a class="nav-link" href="http://localhost:3000" target="_blank">
                <i class="bi bi-shield-lock"></i> Admin
              </a>
            </li>
          </ul>
        </div>
      </div>
    </nav>
    <main class="container mt-4">
      <router-view />
    </main>
    <footer class="bg-dark text-white text-center py-3 mt-5">
      <p class="mb-0">&copy; 2024 Federación de Ajedrez de México</p>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
const showMenu = ref(false)
</script>
