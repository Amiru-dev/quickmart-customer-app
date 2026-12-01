package com.sparkflow.quickmart.customer.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DirectionsResponse {
    private String status;
    private List<Route> routes;

    public String getStatus() {
        return status;
    }

    public List<Route> getRoutes() {
        return routes;
    }

    public static class Route {
        @SerializedName("overview_polyline")
        private OverviewPolyline overviewPolyline;
        private List<Leg> legs;

        public OverviewPolyline getOverviewPolyline() {
            return overviewPolyline;
        }

        public List<Leg> getLegs() {
            return legs;
        }
    }

    public static class OverviewPolyline {
        private String points;

        public String getPoints() {
            return points;
        }
    }

    public static class Leg {
        private TextValue distance;
        private TextValue duration;

        public TextValue getDistance() {
            return distance;
        }

        public TextValue getDuration() {
            return duration;
        }
    }

    public static class TextValue {
        private String text;
        private long value;

        public String getText() {
            return text;
        }

        public long getValue() {
            return value;
        }
    }
}