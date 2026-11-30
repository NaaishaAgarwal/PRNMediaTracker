package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.NoSuchElementException;

import model.Media;
import model.Book;
import model.Movie;
import interfaces.Sortable;
import structures.CustomStack;
import structures.MediaHashMap;
import structures.MediaBST;

public class Library implements Sortable, Iterable<Media> {
    private ArrayList<Media> finished;
    private CustomStack<Media> toConsume;
    private MediaHashMap hashIndex;
    private MediaBST titleTree;

    public boolean addFinished(Media m){
        if (m == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }
        if (finished.contains(m)) {
            return false; 
        }
        m.finish();
        finished.add(m);
        //need to add to hashIndex and titleTree as well
        //haven't added yet because need to implement hashIndex and titleTree first and create the custom add and remove methods for them
        return true;
    }

    public Media addToConsume(Media m){
        if (m == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }
        if (toConsume.contains(m)) {
            return null; 
        }
        toConsume.push((Book) m);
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
        Media m = toConsume.pop();
        m.finish();
        finished.add(m);
        return m;
    }

    
}
