import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Scanner;
import org.json.JSONArray;
import org.json.JSONObject;

public class Project3 {
    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        ArrayList<JSONObject> allSongs = new ArrayList<JSONObject>();
        while (true) {
            System.out.print("Enter an artist name (or 'exit' to quit): ");
            String artist = in.nextLine();
            if (artist.equalsIgnoreCase("exit")) {
                break;
            }
            JSONObject data = retrieveData(artist);
            if (data != null) {
                ArrayList<JSONObject> songs = getSongs(data);
                for (int i = 0; i < songs.size(); i++) {
                    allSongs.add(songs.get(i));
                }
            }
        }
        if (allSongs.size() == 0) {
            System.out.println("No songs were found.");
        } else {
            ArrayList<JSONObject> playlist = createPlaylist(allSongs, in);
            displayPlaylist(playlist);
        }
        in.close();
    }

    public static JSONObject retrieveData(String artist) throws Exception {
        String encodedArtist = URLEncoder.encode(artist, "UTF-8");
        String url = "https://itunes.apple.com/search?term=" + encodedArtist + "&media=music&entity=song&attribute=artistTerm&limit=20&country=US";
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return new JSONObject(response.body());
        } else {
            System.out.println("Failed to retrieve data. Status code: " + response.statusCode());
            return null;
        }
    }

    public static ArrayList<JSONObject> getSongs(JSONObject data) {
        ArrayList<JSONObject> songs = new ArrayList<JSONObject>();
        JSONArray results = data.getJSONArray("results");
        for (int i = 0; i < results.length(); i++) {
            songs.add(results.getJSONObject(i));
        }
        return songs;
    }

    public static void displaySongs (ArrayList<JSONObject> songs) {
        for (int i = 0; i < songs.size(); i++) {
            JSONObject song = songs.get(i);
            System.out.println((i + 1) + ". " + song.getString("trackName") + " by " + song.getString("artistName"));
        }
    }

    public static ArrayList<JSONObject> createPlaylist(ArrayList<JSONObject> songs, Scanner in) {
        ArrayList<JSONObject> availableSongs = new ArrayList<JSONObject>(songs);
        ArrayList<JSONObject> playlist = new ArrayList<JSONObject>();
        while (true) {
            System.out.println();
            System.out.println("Songs you can choose from:");
            if (availableSongs.size() == 0) {
                System.out.println("You have selected all available songs.");
            } else {
                displaySongs(availableSongs);
            }
            System.out.println();
            System.out.print("Enter a song number to add, -1 to undo, or 0 to finish: ");
            int choice = in.nextInt();
            if (choice == 0) {
                break;
            } else if (choice == -1) {
                if (playlist.size() > 0) {
                    JSONObject lastSong = playlist.remove(playlist.size() - 1);
                    availableSongs.add(lastSong);
                    System.out.println("Removed last song from playlist.");
                } else {
                    System.out.println("Your playlist is empty.");
                }
            } else if (choice > 0 && choice <= availableSongs.size()) {
                JSONObject chosenSong = availableSongs.remove(choice - 1);
                playlist.add(chosenSong);
                System.out.println("Added to your playlist.");
            } else {
                System.out.println("That is not a valid choice.");
            }
        }
        return playlist;
    }
    public static void displayPlaylist(ArrayList<JSONObject> playlist) {
        int totalMilliseconds = 0;
        System.out.println();
        System.out.println("Your draft playlist:");
        for (int i = 0; i < playlist.size(); i++) {
            JSONObject song = playlist.get(i);
            System.out.println((i + 1) + ". " + song.getString("trackName") + " by " + song.getString("artistName"));
            totalMilliseconds += song.getInt("trackTimeMillis");
        }
        int totalSeconds = totalMilliseconds / 1000;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        System.out.print("Total runtime: " + minutes + ":");
        if (seconds < 10) {
            System.out.println("0" + seconds);
        } else {
            System.out.println(seconds);
        }
    }
}