package com.streaming.KatMusic.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.streaming.KatMusic.model.Album;
import com.streaming.KatMusic.model.Artista;
import com.streaming.KatMusic.model.Music;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.repository.AlbumRepo;
import com.streaming.KatMusic.repository.ArtistaRepo;
import com.streaming.KatMusic.repository.MusicRepo;
import com.streaming.KatMusic.repository.UserRepo;

@Configuration
public class DatabaseInitializer {

    @Bean
    CommandLineRunner initDatabase(MusicRepo musicRepo, ArtistaRepo artistaRepo, AlbumRepo albumRepo, UserRepo userRepo) {
        return args -> {
            
            if (musicRepo.count() == 0 && userRepo.count() == 0) {
                Artista gustavoCerati = new Artista();
                gustavoCerati.setNombre("Gustavo Cerati");
                artistaRepo.save(gustavoCerati);

                Artista joseJose = new Artista();
                joseJose.setNombre("José José");
                artistaRepo.save(joseJose);

                Artista nirvana = new Artista();
                nirvana.setNombre("Nirvana");
                artistaRepo.save(nirvana);

                Artista brunoMars = new Artista();
                brunoMars.setNombre("Bruno Mars");
                artistaRepo.save(brunoMars);

                Artista billieEilish = new Artista();
                billieEilish.setNombre("Billie Eilish");
                artistaRepo.save(billieEilish);

                // Insertar álbumes
                Album bocanada = new Album();
                bocanada.setTitulo("Bocanada");
                bocanada.setArtista(gustavoCerati);
                albumRepo.save(bocanada);

                Album secreto = new Album();
                secreto.setTitulo("Secreto");
                secreto.setArtista(joseJose);
                albumRepo.save(secreto);

                Album nevermind = new Album();
                nevermind.setTitulo("Nevermind");
                nevermind.setArtista(nirvana);
                albumRepo.save(nevermind);

                Album doWops = new Album();
                doWops.setTitulo("Do-Wops & Hooligans");
                doWops.setArtista(brunoMars);
                albumRepo.save(doWops);

                Album happierThanEver = new Album();
                happierThanEver.setTitulo("Happier Than Ever");
                happierThanEver.setArtista(billieEilish);
                albumRepo.save(happierThanEver);

                User testuser = new User();
                testuser.setUsername("testuser");
                testuser.setPassword("password123");
                testuser.setEmail("test@example.com");
                testuser.setPlan("Free");
                userRepo.save(testuser);

                User premiumuser = new User();
                premiumuser.setUsername("premiumuser");
                premiumuser.setPassword("password123");
                premiumuser.setEmail("premium@example.com");
                premiumuser.setPlan("Premium");
                userRepo.save(premiumuser);

                User familyuser = new User();
                familyuser.setUsername("familyuser");
                familyuser.setPassword("password123");
                familyuser.setEmail("family@example.com");
                familyuser.setPlan("Familiar");
                userRepo.save(familyuser);

                Music crimen = new Music();
                crimen.setTitulo("Crimen");
                crimen.setArtista(gustavoCerati);
                crimen.setAlbum(bocanada);
                crimen.setDuracion("4:30");
                crimen.setReproducciones(1500);
                crimen.setRutaArchivo("/musica/Crimen.mp3");
                musicRepo.save(crimen);

                Music aquiAhora = new Music();
                aquiAhora.setTitulo("Aquí & Ahora");
                aquiAhora.setArtista(gustavoCerati);
                aquiAhora.setAlbum(bocanada);
                aquiAhora.setDuracion("3:45");
                aquiAhora.setReproducciones(1200);
                aquiAhora.setRutaArchivo("/musica/Gustavo Cerati - Aquí & Ahora (Los Primeros 3 Minutos) (Official Audio).mp3");
                musicRepo.save(aquiAhora);

                Music almohada = new Music();
                almohada.setTitulo("Almohada");
                almohada.setArtista(joseJose);
                almohada.setAlbum(secreto);
                almohada.setDuracion("4:00");
                almohada.setReproducciones(2000);
                almohada.setRutaArchivo("/musica/José José - Almohada (Letra  Lyrics).mp3");
                musicRepo.save(almohada);

                Music el = new Music();
                el.setTitulo("Él");
                el.setArtista(joseJose);
                el.setAlbum(secreto);
                el.setDuracion("3:50");
                el.setReproducciones(1800);
                el.setRutaArchivo("/musica/José José - Él (Him) (Cover Audio).mp3");
                musicRepo.save(el);

                Music smellsLike = new Music();
                smellsLike.setTitulo("Smells Like Teen Spirit");
                smellsLike.setArtista(nirvana);
                smellsLike.setAlbum(nevermind);
                smellsLike.setDuracion("5:01");
                smellsLike.setReproducciones(5000);
                smellsLike.setRutaArchivo("/musica/Nirvana - Smells Like Teen Spirit (Official Music Video).mp3");
                musicRepo.save(smellsLike);

                Music somethingInTheWay = new Music();
                somethingInTheWay.setTitulo("Something In The Way");
                somethingInTheWay.setArtista(nirvana);
                somethingInTheWay.setAlbum(nevermind);
                somethingInTheWay.setDuracion("3:46");
                somethingInTheWay.setReproducciones(3000);
                somethingInTheWay.setRutaArchivo("/musica/Nirvana - Something In The Way (Audio).mp3");
                musicRepo.save(somethingInTheWay);

                Music justTheWayYouAre = new Music();
                justTheWayYouAre.setTitulo("Just The Way You Are");
                justTheWayYouAre.setArtista(brunoMars);
                justTheWayYouAre.setAlbum(doWops);
                justTheWayYouAre.setDuracion("3:40");
                justTheWayYouAre.setReproducciones(4000);
                justTheWayYouAre.setRutaArchivo("/musica/Bruno Mars - Just The Way You Are (Official Music Video).mp3");
                musicRepo.save(justTheWayYouAre);

                Music theLazySong = new Music();
                theLazySong.setTitulo("The Lazy Song");
                theLazySong.setArtista(brunoMars);
                theLazySong.setAlbum(doWops);
                theLazySong.setDuracion("3:08");
                theLazySong.setReproducciones(3500);
                theLazySong.setRutaArchivo("/musica/Bruno Mars - The Lazy Song (Official Music Video).mp3");
                musicRepo.save(theLazySong);

                Music wildflower = new Music();
                wildflower.setTitulo("WILDFLOWER");
                wildflower.setArtista(billieEilish);
                wildflower.setAlbum(happierThanEver);
                wildflower.setDuracion("3:48");
                wildflower.setReproducciones(2500);
                wildflower.setRutaArchivo("/musica/Billie Eilish - WILDFLOWER (Official Lyric Video).mp3");
                musicRepo.save(wildflower);

                Music birdsOfAFeather = new Music();
                birdsOfAFeather.setTitulo("BIRDS OF A FEATHER");
                birdsOfAFeather.setArtista(billieEilish);
                birdsOfAFeather.setAlbum(happierThanEver);
                birdsOfAFeather.setDuracion("3:18");
                birdsOfAFeather.setReproducciones(2200);
                birdsOfAFeather.setRutaArchivo("/musica/BIRDS OF A FEATHER.mp3");
                musicRepo.save(birdsOfAFeather);
            }
        };
    }
}
