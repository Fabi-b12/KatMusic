class AdvancedSearch {
    constructor() {
        this.unifiedSearchInput = document.getElementById('unifiedSearchInput');
        this.unifiedSearchBtn = document.getElementById('unifiedSearchBtn');
        this.deezerSearchInput = document.getElementById('deezerSearchInput');
        this.deezerSearchBtn = document.getElementById('deezerSearchBtn');
        this.spotifySearchInput = document.getElementById('spotifySearchInput');
        this.spotifySearchBtn = document.getElementById('spotifySearchBtn');
        this.nodejsSearchInput = document.getElementById('nodejsSearchInput');
        this.nodejsSearchBtn = document.getElementById('nodejsSearchBtn');

        this.unifiedResults = document.getElementById('unifiedResults');
        this.deezerResults = document.getElementById('deezerResults');
        this.spotifyResults = document.getElementById('spotifyResults');
        this.nodejsResults = document.getElementById('nodejsResults');

        this.loading = document.getElementById('loading');
        this.noResults = document.getElementById('noResults');
        this.previewModal = new bootstrap.Modal(document.getElementById('previewModal'));

        this.init();
    }

    init() {
        // Unified search
        this.unifiedSearchBtn.addEventListener('click', () => this.performUnifiedSearch());
        this.unifiedSearchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.performUnifiedSearch();
        });

        // Deezer search
        this.deezerSearchBtn.addEventListener('click', () => this.performDeezerSearch());
        this.deezerSearchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.performDeezerSearch();
        });

        // Spotify search
        this.spotifySearchBtn.addEventListener('click', () => this.performSpotifySearch());
        this.spotifySearchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.performSpotifySearch();
        });

        // Node.js search
        this.nodejsSearchBtn.addEventListener('click', () => this.performNodeJsSearch());
        this.nodejsSearchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.performNodeJsSearch();
        });
    }

    async performUnifiedSearch() {
        const query = this.unifiedSearchInput.value.trim();
        if (!query) {
            alert('Por favor ingresa un término de búsqueda');
            return;
        }

        this.showLoading();
        this.hideNoResults();

        try {
            const response = await fetch(`/api/v1/unified/search/tracks?query=${encodeURIComponent(query)}&limit=5`);
            const results = await response.json();

            this.hideLoading();

            if (this.isEmptyResults(results)) {
                this.showNoResults();
            } else {
                this.displayUnifiedResults(results);
            }
        } catch (error) {
            console.error('Error en la búsqueda unificada:', error);
            this.hideLoading();
            this.showNoResults();
        }
    }

    async performDeezerSearch() {
        const query = this.deezerSearchInput.value.trim();
        if (!query) {
            alert('Por favor ingresa un término de búsqueda');
            return;
        }

        this.showLoading();
        this.hideNoResults();

        try {
            const response = await fetch(`/api/v1/deezer/search/tracks?query=${encodeURIComponent(query)}&limit=20`);
            const tracks = await response.json();

            this.hideLoading();

            if (tracks.length === 0) {
                this.showNoResults();
            } else {
                this.displayResults(tracks, this.deezerResults, 'deezer');
            }
        } catch (error) {
            console.error('Error en la búsqueda Deezer:', error);
            this.hideLoading();
            this.showNoResults();
        }
    }

    async performSpotifySearch() {
        const query = this.spotifySearchInput.value.trim();
        if (!query) {
            alert('Por favor ingresa un término de búsqueda');
            return;
        }

        this.showLoading();
        this.hideNoResults();

        try {
            const response = await fetch(`/api/v1/spotify/search/tracks?query=${encodeURIComponent(query)}&limit=20`);
            const tracks = await response.json();

            this.hideLoading();

            if (tracks.length === 0) {
                this.showNoResults();
            } else {
                this.displayResults(tracks, this.spotifyResults, 'spotify');
            }
        } catch (error) {
            console.error('Error en la búsqueda Spotify:', error);
            this.hideLoading();
            this.showNoResults();
        }
    }

    async performNodeJsSearch() {
        const query = this.nodejsSearchInput.value.trim();
        if (!query) {
            alert('Por favor ingresa un término de búsqueda');
            return;
        }

        this.showLoading();
        this.hideNoResults();

        try {
            const response = await fetch(`/api/v1/nodejs/search/tracks?query=${encodeURIComponent(query)}&limit=20`);
            const tracks = await response.json();

            this.hideLoading();

            if (tracks.length === 0) {
                this.showNoResults();
            } else {
                this.displayResults(tracks, this.nodejsResults, 'nodejs');
            }
        } catch (error) {
            console.error('Error en la búsqueda Node.js:', error);
            this.hideLoading();
            this.showNoResults();
        }
    }

    displayUnifiedResults(results) {
        let allTracks = [];

        // Combinar resultados de todas las plataformas
        Object.keys(results).forEach(platform => {
            if (results[platform] && Array.isArray(results[platform])) {
                results[platform].forEach(track => {
                    track.platform = platform;
                    allTracks.push(track);
                });
            }
        });

        // Mezclar resultados aleatoriamente para variedad
        allTracks = this.shuffleArray(allTracks);

        this.unifiedResults.innerHTML = allTracks.map(track => this.createUnifiedTrackCard(track)).join('');
    }

    displayResults(tracks, container, platform) {
        container.innerHTML = tracks.map(track => this.createTrackCard(track, platform)).join('');
    }

    createUnifiedTrackCard(track) {
        const artist = track.artist || {};
        const album = track.album || {};
        const title = (track.title || 'Sin título').length > 35 ? (track.title || 'Sin título').substring(0, 35) + '...' : (track.title || 'Sin título');
        const artistName = (artist.name || 'Artista desconocido').length > 25 ? (artist.name || 'Artista desconocido').substring(0, 25) + '...' : (artist.name || 'Artista desconocido');

        return `
            <div class="card track-card">
                <div class="card-body">
                    <div class="row align-items-center g-2">
                        <div class="col-auto">
                            <img src="${album.cover || '/img/portada.png'}" alt="Portada" class="track-image" onerror="this.src='/img/portada.png'">
                        </div>
                        <div class="col" style="min-width: 0;">
                            <h6 class="card-title mb-0" style="font-size: 0.9rem; font-weight: 600; line-height: 1.3;">${title}</h6>
                            <p class="card-text text-muted mb-0" style="font-size: 0.8rem; line-height: 1.2;">
                                <i class="fas fa-user" style="font-size: 0.7rem;"></i> ${artistName}
                                <span class="d-none d-lg-inline" style="font-size: 0.75rem;">
                                    ${album.title && album.title.length > 0 ? ` • ${album.title.substring(0, 20)}${album.title.length > 20 ? '...' : ''}` : ''}
                                </span>
                                <span class="d-none d-md-inline" style="font-size: 0.75rem;"> • <i class="fas fa-clock"></i> ${this.formatDuration(track.duration)}</span>
                            </p>
                        </div>
                        <div class="col-auto">
                            <div class="d-flex gap-2 align-items-center">
                                <span class="platform-badge ${track.platform} d-none d-sm-inline" style="position: static; font-size: 0.7rem; padding: 0.2rem 0.4rem;">${track.platform}</span>
                                <button class="btn preview-btn" onclick="advancedSearch.showPreview('${track.id}', '${track.title}', '${artist.name}', '${album.cover || '/img/portada.png'}', '${track.preview || ''}')" title="Vista previa">
                                    <i class="fas fa-play"></i>
                                </button>
                                <button class="btn add-btn" onclick="advancedSearch.addToLibrary('${track.id}', '${track.title}', '${artist.name}', '${album.title || ''}', ${track.duration})">
                                    <i class="fas fa-plus"></i><span class="d-none d-sm-inline"> Agregar</span>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    createTrackCard(track, platform) {
        const artist = track.artist || {};
        const album = track.album || {};
        const title = (track.title || 'Sin título').length > 35 ? (track.title || 'Sin título').substring(0, 35) + '...' : (track.title || 'Sin título');
        const artistName = (artist.name || 'Artista desconocido').length > 25 ? (artist.name || 'Artista desconocido').substring(0, 25) + '...' : (artist.name || 'Artista desconocido');

        return `
            <div class="card track-card">
                <div class="card-body">
                    <div class="row align-items-center g-2">
                        <div class="col-auto">
                            <img src="${album.cover || '/img/portada.png'}" alt="Portada" class="track-image" onerror="this.src='/img/portada.png'">
                        </div>
                        <div class="col" style="min-width: 0;">
                            <h6 class="card-title mb-0" style="font-size: 0.9rem; font-weight: 600; line-height: 1.3;">${title}</h6>
                            <p class="card-text text-muted mb-0" style="font-size: 0.8rem; line-height: 1.2;">
                                <i class="fas fa-user" style="font-size: 0.7rem;"></i> ${artistName}
                                <span class="d-none d-lg-inline" style="font-size: 0.75rem;">
                                    ${album.title && album.title.length > 0 ? ` • ${album.title.substring(0, 20)}${album.title.length > 20 ? '...' : ''}` : ''}
                                </span>
                                <span class="d-none d-md-inline" style="font-size: 0.75rem;"> • <i class="fas fa-clock"></i> ${this.formatDuration(track.duration)}</span>
                            </p>
                        </div>
                        <div class="col-auto">
                            <div class="d-flex gap-2">
                                <button class="btn preview-btn" onclick="advancedSearch.showPreview('${track.id}', '${track.title}', '${artist.name}', '${album.cover || '/img/portada.png'}', '${track.preview || ''}')" title="Vista previa">
                                    <i class="fas fa-play"></i>
                                </button>
                                <button class="btn add-btn" onclick="advancedSearch.addToLibrary('${track.id}', '${track.title}', '${artist.name}', '${album.title || ''}', ${track.duration})">
                                    <i class="fas fa-plus"></i><span class="d-none d-sm-inline"> Agregar</span>
                                </button>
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
            const musicData = {
                titulo: title,
                artista: artist,
                album: album,
                duracion: this.formatDuration(duration),
                rutaArchivo: `api_${trackId}.mp3`
            };

            const response = await fetch('/music/add-from-deezer', {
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

    showLoading() {
        this.loading.classList.remove('d-none');
    }

    hideLoading() {
        this.loading.classList.add('d-none');
    }

    showNoResults() {
        this.noResults.classList.remove('d-none');
    }

    hideNoResults() {
        this.noResults.classList.add('d-none');
    }

    isEmptyResults(results) {
        return !results || Object.values(results).every(arr => !arr || arr.length === 0);
    }

    shuffleArray(array) {
        for (let i = array.length - 1; i > 0; i--) {
            const j = Math.floor(Math.random() * (i + 1));
            [array[i], array[j]] = [array[j], array[i]];
        }
        return array;
    }
}

// Inicializar búsqueda avanzada cuando el DOM esté listo
document.addEventListener('DOMContentLoaded', function () {
    window.advancedSearch = new AdvancedSearch();
});
