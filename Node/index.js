const express = require('express');
const SpotifyWebApi = require('spotify-web-api-node');
const axios = require('axios');
const cors = require('cors');

const app = express();
const PORT = 3000;

// Middleware
app.use(cors());
app.use(express.json());

// Configuración de Spotify API
const spotifyApi = new SpotifyWebApi({
    clientId: '5f8896dd609340418bc10df780e0ac54',
    clientSecret: '8b964ccac51641cd8edca3515dffbb63'
});

// Función para obtener token de acceso
async function getAccessToken() {
    try {
        const data = await spotifyApi.clientCredentialsGrant();
        spotifyApi.setAccessToken(data.body['access_token']);
        console.log('Token de acceso obtenido correctamente');
        return data.body['access_token'];
    } catch (error) {
        console.error('Error obteniendo token de acceso:', error);
        throw error;
    }
}

// Inicializar token al iniciar el servidor
getAccessToken();

// Refresh token cada hora
setInterval(getAccessToken, 3600000);

// Rutas de la API

// Buscar tracks
app.get('/api/search/tracks', async (req, res) => {
    try {
        const { q, limit = 20 } = req.query;

        if (!q) {
            return res.status(400).json({ error: 'Parámetro de búsqueda requerido' });
        }

        const data = await spotifyApi.searchTracks(q, { limit: parseInt(limit) });
        res.json(data.body.tracks.items);
    } catch (error) {
        console.error('Error buscando tracks:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
});

// Buscar artistas
app.get('/api/search/artists', async (req, res) => {
    try {
        const { q, limit = 20 } = req.query;

        if (!q) {
            return res.status(400).json({ error: 'Parámetro de búsqueda requerido' });
        }

        const data = await spotifyApi.searchArtists(q, { limit: parseInt(limit) });
        res.json(data.body.artists.items);
    } catch (error) {
        console.error('Error buscando artistas:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
});

// Buscar álbumes
app.get('/api/search/albums', async (req, res) => {
    try {
        const { q, limit = 20 } = req.query;

        if (!q) {
            return res.status(400).json({ error: 'Parámetro de búsqueda requerido' });
        }

        const data = await spotifyApi.searchAlbums(q, { limit: parseInt(limit) });
        res.json(data.body.albums.items);
    } catch (error) {
        console.error('Error buscando álbumes:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
});

// Obtener track por ID
app.get('/api/tracks/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const data = await spotifyApi.getTrack(id);
        res.json(data.body);
    } catch (error) {
        console.error('Error obteniendo track:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
});

// Obtener artista por ID
app.get('/api/artists/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const data = await spotifyApi.getArtist(id);
        res.json(data.body);
    } catch (error) {
        console.error('Error obteniendo artista:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
});

// Obtener álbum por ID
app.get('/api/albums/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const data = await spotifyApi.getAlbum(id);
        res.json(data.body);
    } catch (error) {
        console.error('Error obteniendo álbum:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
});

// Crear playlist
app.post('/api/playlists/create', async (req, res) => {
    try {
        const { name, description, public: isPublic } = req.body;

        // Aquí necesitarías el userId del usuario autenticado
        // Por simplicidad, usaremos un userId hardcodeado o deberías implementar autenticación
        const userId = 'your_spotify_user_id'; // Reemplaza con el ID real del usuario

        const data = await spotifyApi.createPlaylist(userId, name, {
            description,
            public: isPublic
        });

        res.json(data.body);
    } catch (error) {
        console.error('Error creando playlist:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
}); // IMPLEMENTAR AUTENTICACION

// Agregar tracks a playlist
app.post('/api/playlists/add-tracks', async (req, res) => {
    try {
        const { playlistId, tracks } = req.body;

        const data = await spotifyApi.addTracksToPlaylist(playlistId, tracks);
        res.json(data.body);
    } catch (error) {
        console.error('Error agregando tracks a playlist:', error);
        res.status(500).json({ error: 'Error interno del servidor' });
    }
});

// Endpoint de health check
app.get('/api/health', (req, res) => {
    res.json({ status: 'OK', message: 'Node.js API Server is running' });
});

// Manejo de errores global
app.use((error, req, res, next) => {
    console.error('Error no manejado:', error);
    res.status(500).json({ error: 'Error interno del servidor' });
});

// Iniciar servidor
app.listen(PORT, () => {
    console.log(`Servidor Node.js corriendo en http://localhost:${PORT}`);
    console.log(`API disponible en http://localhost:${PORT}/api`);
});
