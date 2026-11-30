package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.NoSuchElementException;

import model.Media;
import interfaces.Sortable;
import structures.CustomStack;
import structures.MediaHashMap;
import structures.MediaBST;

public class Library implements Sortable, Iterable<Media> {
    private final ArrayList<Media> finished;
    private final CustomStack<Media> toConsume;
    private final MediaHashMap hashIndex;
    private final MediaBST titleTree;

    public Library() {
        finished = new ArrayList<>();
        toConsume = new CustomStack<>();
        hashIndex = new MediaHashMap();
        titleTree = new MediaBST();
    }

    public boolean addFinished(String title, Media m){
        if (m == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }
        if (hashIndex.contains(m)) {
            return false; 
        }
        m.finish();
        finished.add(m);
        hashIndex.put(title, m);
        titleTree.insert(title, m);
        return true;
    }

    public Media addToConsume(Media m){
        if (m == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }
        if (toConsume.contains(m)) {
            return null; 
        }
        toConsume.push(m);
        return m;
    }

    public Media peekToConsume() {
        if (toConsume.isEmpty()) {
            return null; 
        }
        return toConsume.peek();
    }

    public Media popToConsume() {why 
        if (toConsume.isEmpty()) {
            return null; 
        }
        return toConsume.pop();
    }

    public Media finishFirstToConsume() {
        if (toConsume.isEmpty()) {
            return null; 
        }
        Media m = toConsume.peek();

        if (hashIndex.contains(m)) {
            return null; 
        }

        toConsume.pop();
        addFinished(m);

        return m;
    }

    public Media findExact(String type, String title) {
        return hashIndex.get(type, title);
    }

    public List<Media> searchTitles(String query) {
        return titleTree.searchDFS(query);
    }

    @Override
    public List<Media> sortByTitle() {
        return titleTree.inOrder();
    }

    @Override
    public List<Media> sortByGenre() {
        List<Media> sortedList = new ArrayList<>(finished);
        sortedList.sort((m1, m2) -> m1.compareGenreTo(m2));
        return sortedList;
    }

    public List<Media> sortByYear() {
        List<Media> sortedList = new ArrayList<>(finished);
        sortedList.sort((m1, m2) -> m1.compareYearTo(m2));
        return sortedList;
    }

    public List<Media> sortByType() {
        List<Media> sortedList = new ArrayList<>(finished);
        sortedList.sort((m1, m2) -> m1.compareTypeTo(m2));
        return sortedList;
    }

    @Override
    public List<Media> sortByRating() {
        List<Media> sortedList = new ArrayList<>(finished);
        sortedList.sort((m1, m2) -> m2.compareRatingTo(m1));
        return sortedList;
    }

    private class LibraryIterator implements Iterator<Media> {
        private int index = 0;
    
        @Override
        public boolean hasNext() {
            return index < finished.size();
        }
    
        @Override
        public Media next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No more media");
            }
    
            Media m = finished.get(index);
            index++;
    
            return m;
        }

    }

    @Override
    public Iterator<Media> iterator() {
        return new LibraryIterator();
    }
}
