package com.musicplayer.datastructure;

import com.musicplayer.model.Song;

public class PlaylistSorter {

    public enum SortBy {
        TITLE,
        ARTIST,
        DURATION
    }

    public static void quickSort(Song[] arr, SortBy criteria, boolean ascending) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        recQuickSort(arr, 0, arr.length - 1, criteria, ascending);
    }

    private static void recQuickSort(Song[] arr, int batasKiri, int batasKanan,
                                     SortBy criteria, boolean ascending) {
        if (batasKanan - batasKiri <= 0) {
            return;
        }
        Song pivot = arr[batasKanan];
        int partisi = partitionIt(arr, batasKiri, batasKanan, pivot, criteria, ascending);
        recQuickSort(arr, batasKiri, partisi - 1, criteria, ascending);
        recQuickSort(arr, partisi + 1, batasKanan, criteria, ascending);
    }

    private static int partitionIt(Song[] arr, int batasKiri, int batasKanan, Song pivot,
                                   SortBy criteria, boolean ascending) {
        int indexKiri = batasKiri - 1;
        int indexKanan = batasKanan;

        while (true) {
            while (indexKiri < batasKanan && compare(arr[++indexKiri], pivot, criteria, ascending) < 0) {
                // geser ke kanan
            }
            while (indexKanan > batasKiri && compare(arr[--indexKanan], pivot, criteria, ascending) > 0) {
                // geser ke kiri
            }
            if (indexKiri >= indexKanan) {
                break;
            } else {
                swap(arr, indexKiri, indexKanan);
            }
        }
        swap(arr, indexKiri, batasKanan);
        return indexKiri;
    }

    private static int compare(Song a, Song b, SortBy criteria, boolean ascending) {
        int cmp;
        switch (criteria) {
            case ARTIST:
                cmp = a.getArtist().compareToIgnoreCase(b.getArtist());
                if (cmp == 0) {
                    cmp = a.getTitle().compareToIgnoreCase(b.getTitle());
                }
                break;
            case DURATION:
                cmp = Integer.compare(a.getDurationSec(), b.getDurationSec());
                break;
            case TITLE:
            default:
                cmp = a.getTitle().compareToIgnoreCase(b.getTitle());
                break;
        }
        return ascending ? cmp : -cmp;
    }

    private static void swap(Song[] arr, int one, int two) {
        Song temp = arr[one];
        arr[one] = arr[two];
        arr[two] = temp;
    }
}