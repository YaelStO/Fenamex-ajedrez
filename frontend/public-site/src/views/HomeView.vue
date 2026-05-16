<template>
  <div class="home">
    <div class="jumbotron bg-light p-5 rounded-3 mb-4">
      <h1 class="display-4">Federación de Ajedrez de México</h1>
      <p class="lead">Bienvenido al sistema oficial de la Federación de Ajedrez de México (FEMEXAJEDREZ).</p>
      <hr class="my-4">
      <p>Consulta publicaciones, ratings y afiliados de la comunidad ajedrecista mexicana.</p>
      <div class="d-flex gap-2 flex-wrap">
        <router-link to="/posts" class="btn btn-primary btn-lg">
          <i class="bi bi-newspaper"></i> Publicaciones
        </router-link>
        <router-link to="/ratings" class="btn btn-success btn-lg">
          <i class="bi bi-trophy"></i> Rating
        </router-link>
        <router-link to="/affiliates" class="btn btn-info btn-lg">
          <i class="bi bi-people"></i> Afiliados
        </router-link>
      </div>
    </div>

    <div class="row mb-4">
      <div class="col-md-4">
        <div class="card text-center h-100">
          <div class="card-body">
            <i class="bi bi-newspaper display-3 text-primary"></i>
            <h5 class="card-title mt-2">Publicaciones</h5>
            <p class="card-text">Noticias, convocatorias y comunicados oficiales.</p>
            <router-link to="/posts" class="btn btn-outline-primary">Ver más</router-link>
          </div>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card text-center h-100">
          <div class="card-body">
            <i class="bi bi-trophy display-3 text-success"></i>
            <h5 class="card-title mt-2">Rating</h5>
            <p class="card-text">Consulta el rating nacional e internacional.</p>
            <router-link to="/ratings" class="btn btn-outline-success">Buscar</router-link>
          </div>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card text-center h-100">
          <div class="card-body">
            <i class="bi bi-people display-3 text-info"></i>
            <h5 class="card-title mt-2">Afiliados</h5>
            <p class="card-text">Directorio de jugadores y clubes afiliados.</p>
            <router-link to="/affiliates" class="btn btn-outline-info">Buscar</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
