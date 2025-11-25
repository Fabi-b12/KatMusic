class MusicSearch {
    constructor() {
        this.searchInput = document.getElementById('searchInput');
        this.searchBtn = document.getElementById('searchBtn');
        this.resultsContainer = document.getElementById('results');
        this.loading = document.getElementById('loading');
        this.noResults = document.getElementById('noResults');
        this.previewModal = new bootstrap.Modal(document.getElementById('previewModal'));
        this.addToPlaylistModal = new bootstrap.Modal(document.getElementById('addToPlaylistModal'));

        this.init();
    }

    init() {
        this.searchBtn.addEventListener('click', () => this.performSearch());
        this.searchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                this.performSearch();
            }
        });
    }

    async performSearch() {
        const query = this.searchInput.value.trim();
        if (!query) {
            alert('Por favor ingresa un término de búsqueda');
            return;
        }

        this.showLoading();
        this.hideNoResults();

        try {
            // Usar el endpoint de Java que procesa los datos correctamente
            const response = await fetch(`/api/v1/nodejs/search/tracks?query=${encodeURIComponent(query)}&limit=20`);
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`Error HTTP ${response.status}: ${errorText}`);
            }
            const tracks = await response.json();

            this.hideLoading();

            if (!tracks || tracks.length === 0) {
                this.showNoResults();
            } else {
                this.displayResults(tracks);
            }
        } catch (error) {
            console.error('Error en la búsqueda:', error);
            alert('Error al buscar canciones: ' + error.message);
            this.hideLoading();
            this.showNoResults();
        }
    }

    showLoading() {
        this.loading.style.display = 'block';
        this.resultsContainer.innerHTML = '';
    }

    hideLoading() {
        this.loading.style.display = 'none';
    }

    showNoResults() {
        this.noResults.classList.remove('d-none');
    }

    hideNoResults() {
        this.noResults.classList.add('d-none');
    }

    displayResults(tracks) {
        // Los tracks ya vienen procesados desde el backend Java
        this.resultsContainer.innerHTML = tracks.map(track => this.createTrackCard(track)).join('');
    }

    createTrackCard(track) {
        const artist = track.artist || {};
        const album = track.album || {};

        return `
            <div class="card track-card">
                <div class="card-body">
                    <div class="row align-items-center">
                        <div class="col-auto">
                            <img src="${album.cover || '/img/portada.png'}" alt="Portada" class="track-image" onerror="this.src='/img/portada.png'">
                        </div>
                        <div class="col">
                            <h6 class="card-title mb-1">${track.title || 'Sin título'}</h6>
                            <p class="card-text text-muted mb-1">
                                <small>
                                    <i class="fas fa-user"></i>${artist.name || 'Artista desconocido'}
                                    ${album.title ? ` • <i class="fas fa-compact-disc"></i>${album.title}` : ''}
                                </small>
                            </p>
                            <small class="text-muted">
                                <i class="fas fa-clock"></i>${this.formatDuration(track.duration)}
                            </small>
                        </div>
                        <div class="col-auto">
                            <div class="d-flex gap-2">
                                <button class="btn preview-btn" onclick="musicSearch.showPreview('${track.id}', '${track.title}', '${artist.name}', '${album.cover || '/img/portada.png'}', '${track.preview}')">
                                    <i class="fas fa-play"></i>
                                </button>
                                <div class="dropdown">
                                    <button class="btn add-btn dropdown-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                                        <i class="fas fa-plus"></i>Agregar
                                    </button>
                                    <ul class="dropdown-menu">
                                        <li><a class="dropdown-item" href="#" onclick="musicSearch.addToLibrary('${track.id}', '${track.title}', '${artist.name}', '${album.title || ''}', ${track.duration})">
                                            <i class="fas fa-music me-2"></i>Agregar a Biblioteca
                                        </a></li>
                                        <li><a class="dropdown-item" href="#" onclick="musicSearch.showAddToPlaylistModal('${track.id}', '${track.title}', '${artist.name}', '${album.title || ''}', ${track.duration})">
                                            <i class="fas fa-list me-2"></i>Agregar a Playlist
                                        </a></li>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    formatDuration(seconds) {
        if (!seconds) return '0:00';
        const mins = Math.floor(seconds / 60);
        const secs = seconds % 60;
        return `${mins}:${secs.toString().padStart(2, '0')}`;
    }

    showPreview(trackId, title, artist, cover, previewUrl) {
        const previewContent = document.getElementById('previewContent');
        previewContent.innerHTML = `
            <div class="text-center">
                <img src="${cover}" alt="Portada" class="img-fluid rounded mb-3" style="max-width: 200px;" onerror="this.src='/img/portada.png'">
                <h5>${title}</h5>
                <p class="text-muted">${artist}</p>
                ${previewUrl ? `
                    <audio controls class="w-100" style="max-width: 300px;">
                        <source src="${previewUrl}" type="audio/mpeg">
                        Tu navegador no soporta el elemento audio.
                    </audio>
                ` : '<p class="text-muted">Vista previa no disponible</p>'}
            </div>
        `;

        document.getElementById('previewModalLabel').textContent = `${title} - ${artist}`;
        this.previewModal.show();
    }

    async addToLibrary(trackId, title, artist, album, duration) {
        try {
            // Crear objeto Music con los datos de Spotify
            const musicData = {
                titulo: title,
                artista: artist,
                album: album,
                duracion: this.formatDuration(duration),
                rutaArchivo: `spotify_${trackId}.mp3` // Placeholder para archivo local
            };

            const response = await fetch('/api/v1/music/spotify', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(musicData)
            });

            if (response.ok) {
                alert('Canción agregada exitosamente a tu biblioteca');
            } else {
                const error = await response.text();
                alert('Error al agregar la canción: ' + error);
            }
        } catch (error) {
            console.error('Error:', error);
            alert('Error al agregar la canción');
        }
    }

    async showAddToPlaylistModal(trackId, title, artist, album, duration) {
        try {
            // Obtener las playlists del usuario
            const response = await fetch('/api/v1/playlists/user');
            if (!response.ok) {
                throw new Error('Error al obtener playlists');
            }

            const playlists = await response.json();

            if (playlists.length === 0) {
                alert('No tienes playlists creadas. Crea una playlist primero.');
                return;
            }

            // Crear el contenido del modal
            const playlistsContainer = document.getElementById('playlistsContainer');
            playlistsContainer.innerHTML = playlists.map(playlist => `
                        <div class="form-check">
                            <input class="form-check-input" type="radio" name="playlistSelection" value="${playlist.idPlaylist}" id="playlist${playlist.idPlaylist}">
                            <label class="form-check-label" for="playlist${playlist.idPlaylist}">
                                ${playlist.nombre}
                            </label>
                        </div>
                    `).join('');

            // Agregar botones de acción
            playlistsContainer.innerHTML += `
                        <div class="mt-3">
                            <button type="button" class="btn btn-primary" onclick="musicSearch.addToSelectedPlaylist('${trackId}', '${title}', '${artist}', '${album}', ${duration})">
                                Agregar a Playlist Seleccionada
                            </button>
                        </div>
                    `;

            document.getElementById('addToPlaylistModalLabel').textContent = `Agregar "${title}" a una playlist`;
            this.addToPlaylistModal.show();

        } catch (error) {
            console.error('Error:', error);
            alert('Error al cargar las playlists');
        }
    }

    async addToSelectedPlaylist(trackId, title, artist, album, duration) {
        const selectedPlaylist = document.querySelector('input[name="playlistSelection"]:checked');
        if (!selectedPlaylist) {
            alert('Por favor selecciona una playlist');
            return;
        }

        const playlistId = selectedPlaylist.value;

        try {
            // Primero agregar la canción a la biblioteca si no existe
            const musicData = {
                titulo: title,
                artista: artist,
                album: album,
                duracion: this.formatDuration(duration),
                rutaArchivo: `spotify_${trackId}.mp3`
            };

            // Agregar a biblioteca primero
            const addResponse = await fetch('/api/v1/music/spotify', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(musicData)
            });

            if (!addResponse.ok) {
                const error = await addResponse.text();
                alert('Error al agregar la canción: ' + error);
                return;
            }

            // Obtener el ID de la música agregada (asumiendo que el endpoint devuelve el objeto Music)
            const addedMusic = await addResponse.json();

            // Agregar a la playlist
            const playlistResponse = await fetch(`/playlist/${playlistId}/add-music/${addedMusic.idMusic}`, {
                method: 'POST'
            });

            if (playlistResponse.ok) {
                alert('Canción agregada exitosamente a la playlist');
                this.addToPlaylistModal.hide();
            } else {
                const error = await playlistResponse.text();
                alert('Error al agregar a la playlist: ' + error);
            }

        } catch (error) {
            console.error('Error:', error);
            alert('Error al agregar la canción a la playlist');
        }
    }
}

// Inicializar búsqueda cuando el DOM esté listo
document.addEventListener('DOMContentLoaded', function () {
    window.musicSearch = new MusicSearch();
});
