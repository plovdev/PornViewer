package com.plovdev.pornviewer.core.models.video;

import org.jspecify.annotations.NonNull;

public record VideoRating(int rating, VideoRating.RatingType ratingType) {
    public enum RatingType {
        TOTAL_LIKES, PERCENTAGE, NO_RATING
    }

    @Override
    public @NonNull String toString() {
        if (ratingType == RatingType.NO_RATING) {
            return "";
        } else if (ratingType == RatingType.TOTAL_LIKES) {
            return String.valueOf(rating);
        } else {
            return rating + "%";
        }
    }
}