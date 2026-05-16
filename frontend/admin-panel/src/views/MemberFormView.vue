<template>
  <div>
    <h3>{{ isEdit ? 'Editar' : 'Nuevo' }} Afiliado</h3>
    <form @submit.prevent="save" class="row g-3">
      <div class="col-md-6">
        <label class="form-label">Nombres *</label>
        <input v-model="form.names" class="form-control" required>
      </div>
      <div class="col-md-3">
        <label class="form-label">Apellido Paterno *</label>
        <input v-model="form.paterno" class="form-control" required>
      </div>
      <div class="col-md-3">
        <label class="form-label">Apellido Materno</label>
        <input v-model="form.materno" class="form-control">
      </div>
      <div class="col-md-4">
        <label class="form-label">ID FENAMAC</label>
        <input v-model="form.fenamacId" class="form-control">
      </div>
      <div class="col-md-4">
        <label class="form-label">ID FIDE</label>
        <input v-model="form.fideId" class="form-control">
      </div>
      <div class="col-md-4">
        <label class="form-label">CURP</label>
        <input v-model="form.curp" class="form-control" maxlength="18">
      </div>
      <div class="col-md-6">
        <label class="form-label">Dirección</label>
        <input v-model="form.address" class="form-control">
      </div>
      <div class="col-md-3">
        <label class="form-label">Ciudad</label>
        <input v-model="form.city" class="form-control">
      </div>
      <div class="col-md-3">
        <label class="form-label">Estado</label>
        <input v-model="form.state" class="form-control">
      </div>
      <div class="col-md-4">
        <label class="form-label">Email</label>
        <input v-model="form.email" type="email" class="form-control">
      </div>
      <div class="col-md-4">
        <label class="form-label">Teléfono</label>
        <input v-model="form.phone" class="form-control">
      </div>
      <div class="col-md-4">
        <label class="form-label">Fecha de Nacimiento</label>
        <input v-model="form.birthday" type="date" class="form-control">
      </div>
      <div class="col-md-4">
        <label class="form-label">Título Jugador</label>
        <input v-model="form.jugadorTitle" class="form-control" placeholder="Ej: Maestro FIDE">
      </div>
      <div class="col-md-4">
        <label class="form-label">Título Árbitro</label>
        <input v-model="form.arbitroTitle" class="form-control" placeholder="Ej: Árbitro Nacional">
      </div>
      <div class="col-md-4">
        <label class="form-label">Foto</label>
        <input type="file" class="form-control" @change="e => form.photo = e.target.files[0]">
      </div>
      <div class="col-12">
        <button type="submit" class="btn btn-success">Guardar</button>
        <router-link to="/admin/members" class="btn btn-secondary ms-2">Cancelar</router-link>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { membersAPI } from '../services/api'

const route = useRoute()
const router = useRouter()
const isEdit = !!route.params.id
const form = reactive({
  names: '', paterno: '', materno: '', fenamacId: '', fideId: '',
  curp: '', address: '', city: '', state: '', email: '', phone: '',
  birthday: '', jugadorTitle: '', arbitroTitle: '', photo: null
})

onMounted(async () => {
  if (isEdit) {
    const res = await membersAPI.getById(route.params.id)
    const m = res.data
    Object.assign(form, {
      names: m.names, paterno: m.paterno, materno: m.materno || '',
      fenamacId: m.fenamacId || '', fideId: m.fideId || '',
      curp: m.curp || '', address: m.address || '', city: m.city || '',
      state: m.state || '', email: m.email || '', phone: m.phone || '',
      birthday: m.birthday || '', jugadorTitle: m.jugadorTitle || '',
      arbitroTitle: m.arbitroTitle || ''
    })
  }
})

const save = async () => {
  const fd = new FormData()
  for (const [k, v] of Object.entries(form)) {
    if (v !== null && v !== '') fd.append(k, v)
  }
  try {
    if (isEdit) {
      await membersAPI.update(route.params.id, fd)
    } else {
      await membersAPI.create(fd)
    }
    router.push('/admin/members')
  } catch (e) {
    alert('Error al guardar: ' + (e.response?.data || e.message))
  }
}
</script>
