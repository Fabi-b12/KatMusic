/**
 * Web Audio API Music Player - KatMusic
 * Advanced audio player using Web Audio API for better control
 */

// Web Audio API based music player
class WebAudioPlayer {
    constructor() {
        this.audioContext = null;
        this.currentSource = null;
        this.currentBuffer = null;
        this.isPlaying = false;
        this.currentSongId = null;
        this.volume = 0.7; // Default volume
        this.startTime = 0;
        this.pauseTime = 0;
        this.initializeAudioContext();
    }

    async initializeAudioContext() {
        try {
            // Create AudioContext (with fallback for older browsers)
            this.audioContext = new (window.AudioContext || window.webkitAudioContext)();

            // Create gain node for volume control
            this.gainNode = this.audioContext.createGain();
            this.gainNode.connect(this.audioContext.destination);
            this.gainNode.gain.value = this.volume;

            console.log('Web Audio API initialized successfully');
        } catch (error) {
            console.error('Web Audio API not supported:', error);
            throw new Error('Web Audio API is not supported in this browser');
        }
    }

    async loadAudio(url, songId) {
        try {
            // Resume AudioContext if suspended (required by some browsers)
            if (this.audioContext.state === 'suspended') {
                await this.audioContext.resume();
            }

            // Stop current playback
            this.stop();

            // Fetch audio data
            const response = await fetch(url);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const arrayBuffer = await response.arrayBuffer();

            // Decode audio data
            this.currentBuffer = await this.audioContext.decodeAudioData(arrayBuffer);
            this.currentSongId = songId;

            console.log('Audio loaded successfully:', songId);
            return true;
        } catch (error) {
            console.error('Error loading audio:', error);
            this.onAudioError(songId, error);
            return false;
        }
    }

    play() {
        if (!this.currentBuffer || this.isPlaying) return;

        try {
            // Create buffer source
            this.currentSource = this.audioContext.createBufferSource();
            this.currentSource.buffer = this.currentBuffer;
            this.currentSource.connect(this.gainNode);

            // Calculate start time considering pause/resume
            const offset = this.pauseTime;
            this.startTime = this.audioContext.currentTime - offset;

            // Start playback
            this.currentSource.start(0, offset);
            this.isPlaying = true;

            // Set up end event
            this.currentSource.onended = () => {
                this.isPlaying = false;
                this.pauseTime = 0;
                this.updateButtonStates(this.currentSongId, false);
                console.log('Playback ended for song:', this.currentSongId);
            };

            this.updateButtonStates(this.currentSongId, true);
            console.log('Playing song:', this.currentSongId);
        } catch (error) {
            console.error('Error playing audio:', error);
            this.onAudioError(this.currentSongId, error);
        }
    }

    pause() {
        if (!this.isPlaying || !this.currentSource) return;

        // Calculate pause time
        this.pauseTime = this.audioContext.currentTime - this.startTime;

        // Stop the source
        this.currentSource.stop();
        this.currentSource = null;
        this.isPlaying = false;

        this.updateButtonStates(this.currentSongId, false);
        console.log('Paused song:', this.currentSongId);
    }

    stop() {
        if (this.currentSource) {
            try {
                this.currentSource.stop();
            } catch (error) {
                // Source might already be stopped
            }
            this.currentSource = null;
        }
        this.isPlaying = false;
        this.pauseTime = 0;
        this.startTime = 0;

        if (this.currentSongId) {
            this.updateButtonStates(this.currentSongId, false);
        }
    }

    setVolume(volume) {
        this.volume = Math.max(0, Math.min(1, volume));
        if (this.gainNode) {
            this.gainNode.gain.value = this.volume;
        }
    }

    getCurrentTime() {
        if (!this.isPlaying) return this.pauseTime;
        return this.audioContext.currentTime - this.startTime;
    }

    getDuration() {
        return this.currentBuffer ? this.currentBuffer.duration : 0;
    }

    updateButtonStates(songId, isPlaying) {
        const row = document.querySelector(`[data-song-id="${songId}"]`)?.closest('tr') ||
                   document.querySelector(`[data-song-id="${songId}"]`)?.closest('.card');

        if (row) {
            const playBtn = row.querySelector(`.play-btn[data-song-id="${songId}"]`);
            const pauseBtn = row.querySelector(`.pause-btn[data-song-id="${songId}"]`);

            if (isPlaying) {
                if (playBtn) playBtn.classList.add('d-none');
                if (pauseBtn) pauseBtn.classList.remove('d-none');
            } else {
                if (playBtn) playBtn.classList.remove('d-none');
                if (pauseBtn) pauseBtn.classList.add('d-none');
            }
        }

        // Update visualizer if available
        if (this.analyser && this.visualizerCanvas) {
            if (isPlaying) {
                this.startVisualizer();
            } else {
                this.stopVisualizer();
            }
        }
    }

    onAudioError(songId, error) {
        console.error('Audio error for song:', songId, error);
        const row = document.querySelector(`[data-song-id="${songId}"]`)?.closest('tr') ||
                   document.querySelector(`[data-song-id="${songId}"]`)?.closest('.card');

        if (row) {
            const playBtn = row.querySelector(`.play-btn[data-song-id="${songId}"]`);
            if (playBtn) {
                playBtn.disabled = true;
                playBtn.innerHTML = '<i class="fas fa-exclamation-triangle"></i>';
                playBtn.title = 'Error al cargar el archivo de audio';
            }
        }
    }

    // Visualizer methods
    initializeVisualizer(canvasId) {
        try {
            this.visualizerCanvas = document.getElementById(canvasId);
            if (!this.visualizerCanvas) {
                console.warn('Visualizer canvas not found:', canvasId);
                return false;
            }

            // Create analyser node
            this.analyser = this.audioContext.createAnalyser();
            this.analyser.fftSize = 256;
            this.analyser.smoothingTimeConstant = 0.8;

            // Connect analyser to gain node
            this.gainNode.connect(this.analyser);

            // Set up canvas
            this.canvasContext = this.visualizerCanvas.getContext('2d');
            this.bufferLength = this.analyser.frequencyBinCount;
            this.dataArray = new Uint8Array(this.bufferLength);

            console.log('Visualizer initialized successfully');
            return true;
        } catch (error) {
            console.error('Error initializing visualizer:', error);
            return false;
        }
    }

    startVisualizer() {
        if (!this.analyser || !this.visualizerCanvas) return;

        const draw = () => {
            if (!this.isPlaying) return;

            requestAnimationFrame(draw);

            this.analyser.getByteFrequencyData(this.dataArray);

            const canvas = this.visualizerCanvas;
            const ctx = this.canvasContext;
            const width = canvas.width;
            const height = canvas.height;

            // Clear canvas
            ctx.fillStyle = 'rgb(20, 20, 20)';
            ctx.fillRect(0, 0, width, height);

            // Draw frequency bars
            const barWidth = (width / this.bufferLength) * 2.5;
            let barHeight;
            let x = 0;

            for (let i = 0; i < this.bufferLength; i++) {
                barHeight = (this.dataArray[i] / 255) * height;

                // Create gradient color based on frequency
                const hue = (i / this.bufferLength) * 360;
                ctx.fillStyle = `hsl(${hue}, 70%, 50%)`;

                ctx.fillRect(x, height - barHeight, barWidth, barHeight);

                x += barWidth + 1;
            }
        };

        draw();
    }

    stopVisualizer() {
        if (this.visualizerCanvas && this.canvasContext) {
            const ctx = this.canvasContext;
            const canvas = this.visualizerCanvas;

            // Clear canvas
            ctx.fillStyle = 'rgb(20, 20, 20)';
            ctx.fillRect(0, 0, canvas.width, canvas.height);
        }
    }

    // Cleanup method
    dispose() {
        this.stop();
        this.stopVisualizer();
        if (this.audioContext) {
            this.audioContext.close();
        }
    }
}

// Initialize the Web Audio player
document.addEventListener('DOMContentLoaded', function() {
    window.webAudioPlayer = new WebAudioPlayer();

    // Initialize visualizer after a short delay to ensure DOM is ready
    setTimeout(() => {
        if (window.webAudioPlayer.initializeVisualizer('audioVisualizer')) {
            console.log('Audio visualizer initialized');
        }
    }, 100);
});

// Functions for Thymeleaf templates - Updated to use Web Audio API
async function playSong(button) {
    const songId = button.getAttribute('data-song-id');
    const audioUrl = button.getAttribute('data-song-url');

    if (!audioUrl) {
        console.error('No audio URL found for song:', songId);
        return;
    }

    try {
        // Load audio using Web Audio API
        const loaded = await window.webAudioPlayer.loadAudio(audioUrl, songId);
        if (loaded) {
            // Play the loaded audio
            window.webAudioPlayer.play();
        }
    } catch (error) {
        console.error('Error in playSong:', error);
        if (error.name === 'NotAllowedError') {
            alert('Haz click en el botón para reproducir la música');
        }
    }
}

function pauseSong(button) {
    const songId = button.getAttribute('data-song-id');

    // Check if this is the currently playing song
    if (window.webAudioPlayer.currentSongId === songId) {
        window.webAudioPlayer.pause();
    }
}

// Function to play entire playlist (plays all songs sequentially)
async function playPlaylist() {
    const playButtons = document.querySelectorAll('.play-btn[data-song-url]');
    if (playButtons.length === 0) return;

    let currentIndex = 0;

    async function playNext() {
        if (currentIndex < playButtons.length) {
            const button = playButtons[currentIndex];
            const songId = button.getAttribute('data-song-id');
            const audioUrl = button.getAttribute('data-song-url');

            if (audioUrl) {
                try {
                    const loaded = await window.webAudioPlayer.loadAudio(audioUrl, songId);
                    if (loaded) {
                        window.webAudioPlayer.play();

                        // Set up event listener for when this song ends
                        const checkEnded = setInterval(() => {
                            if (!window.webAudioPlayer.isPlaying && window.webAudioPlayer.currentSongId === songId) {
                                clearInterval(checkEnded);
                                currentIndex++;
                                playNext();
                            }
                        }, 100);
                    } else {
                        // Skip to next song if loading failed
                        currentIndex++;
                        playNext();
                    }
                } catch (error) {
                    console.error('Error playing song in playlist:', error);
                    currentIndex++;
                    playNext();
                }
            } else {
                currentIndex++;
                playNext();
            }
        }
    }

    playNext();
}

// Additional utility functions for Web Audio API
function setVolume(volume) {
    if (window.webAudioPlayer) {
        window.webAudioPlayer.setVolume(volume);
    }
}

function getCurrentPlaybackTime() {
    if (window.webAudioPlayer) {
        return window.webAudioPlayer.getCurrentTime();
    }
    return 0;
}

function getAudioDuration() {
    if (window.webAudioPlayer) {
        return window.webAudioPlayer.getDuration();
    }
    return 0;
}
