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
    private ArrayList<Media> finished;
    private CustomStack<Media> toConsume;
    private MediaHashMap hashIndex;
    private MediaBST titleTree;

    public Library() {
        finished = new ArrayList<>();
        toConsume = new CustomStack<>();
        hashIndex = new MediaHashMap();
        titleTree = new MediaBST();
    }

    public boolean addFinished(Media m){
        if (m == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }
        if (finished.contains(m)) {
            return false; 
        }
        m.finish();
        finished.add(m);
        hashIndex.put(m);
        titleTree.insert(m);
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

    public Media popToConsume() {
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
        sortedList.sort((m1, m2) -> m1.getGenre().compareToIgnoreCase(m2.getGenre()));
        return sortedList;
    }

    @Override
    public List<Media> sortByRating() {
        List<Media> sortedList = new ArrayList<>(finished);
        sorted.sort((m1, m2) -> m2.compareRatingTo(m1));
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
