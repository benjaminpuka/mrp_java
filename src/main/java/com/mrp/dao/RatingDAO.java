package com.mrp.dao;

import com.mrp.model.Rating;
import com.mrp.util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RatingDAO {
    public static int insert(int mediaId, int userId, int stars, String comment) throws SQLException {
        String sql = "INSERT INTO ratings(media_id,user_id,stars,comment,confirmed) VALUES(?,?,?,?,false) RETURNING id";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mediaId);
            ps.setInt(2, userId);
            ps.setInt(3, stars);
            ps.setString(4, comment);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    public static Rating get(int id) throws SQLException {
        String sql = "SELECT r.*, u.username FROM ratings r JOIN users u ON u.id=r.user_id WHERE r.id=?";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return map(rs);
            }
        }
    }

    public static void update(int id, Integer stars, String comment, Boolean confirmed) throws SQLException {
        String sql = "UPDATE ratings SET stars=COALESCE(?, stars), comment=COALESCE(?, comment), confirmed=COALESCE(?, confirmed), updated_at=NOW() WHERE id=?";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (stars != null) ps.setInt(1, stars); else ps.setNull(1, Types.INTEGER);
            ps.setString(2, comment);
            if (confirmed != null) ps.setBoolean(3, confirmed); else ps.setNull(3, Types.BOOLEAN);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public static void delete(int id) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM ratings WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public static void like(int id) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("UPDATE ratings SET likes = likes + 1 WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public static List<Rating> listForMedia(int mediaId) throws SQLException {
        String sql = "SELECT r.*, u.username FROM ratings r JOIN users u ON u.id=r.user_id WHERE r.media_id=? AND (r.confirmed OR r.user_id=u.id) ORDER BY r.created_at DESC";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Rating> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public static boolean isOwner(int ratingId, int userId) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM ratings WHERE id=? AND user_id=?")) {
            ps.setInt(1, ratingId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static Rating map(ResultSet rs) throws SQLException {
        Rating r = new Rating();
        r.id = rs.getInt("id");
        r.mediaId = rs.getInt("media_id");
        r.userId = rs.getInt("user_id");
        r.username = rs.getString("username");
        r.stars = rs.getInt("stars");
        r.comment = rs.getString("comment");
        r.confirmed = rs.getBoolean("confirmed");
        r.likes = rs.getInt("likes");
        return r;
    }
}