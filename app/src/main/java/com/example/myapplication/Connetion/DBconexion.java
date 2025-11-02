package com.example.myapplication.Connetion;

import android.util.Log;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DBconexion {

    private FirebaseFirestore db;
    private CollectionReference registroRef;
    private CollectionReference usersRef;
    private CollectionReference pedidosRef;

    public DBconexion() {
        db = FirebaseFirestore.getInstance();
        registroRef = db.collection("registro");
        usersRef = db.collection("users");
        pedidosRef = db.collection("pedidos");
    }

    public void checkUser(String username, String password, final CallbackBoolean callback) {
        usersRef.document(username).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && password.equals(doc.getString("password"))) {
                        callback.onResult(true);
                    } else {
                        callback.onResult(false);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al verificar usuario", e);
                    callback.onResult(false);
                });
    }

    public void userExists(String username, final CallbackBoolean callback) {
        registroRef.document(username).get()
                .addOnSuccessListener(doc -> callback.onResult(doc.exists()))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    public void emailExists(String email, final CallbackBoolean callback) {
        registroRef.whereEqualTo("email", email).get()
                .addOnSuccessListener(query -> callback.onResult(!query.isEmpty()))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    public void addUserRegistro(String nombre, String email, String telefono, String username, String password,
                                final CallbackBoolean callback) {

        Map<String, Object> registroUser = new HashMap<>();
        registroUser.put("nombre", nombre);
        registroUser.put("email", email);
        registroUser.put("telefono", telefono);
        registroUser.put("username", username);
        registroUser.put("password", password);

        Map<String, Object> loginUser = new HashMap<>();
        loginUser.put("username", username);
        loginUser.put("password", password);

        registroRef.document(username)
                .set(registroUser)
                .addOnSuccessListener(aVoid -> {
                    usersRef.document(username)
                            .set(loginUser)
                            .addOnSuccessListener(aVoid2 -> callback.onResult(true))
                            .addOnFailureListener(e -> {
                                Log.e("Firestore", "Error al agregar a users", e);
                                callback.onResult(false);
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al agregar a registro", e);
                    callback.onResult(false);
                });
    }

    // Método para guardar pedido (incluye imagenResId)
    public void guardarPedido(String username, String productos, double total, String estado, int imagenResId, final CallbackBoolean callback) {
        Map<String, Object> pedido = new HashMap<>();
        pedido.put("username", username);
        pedido.put("productos", productos);
        pedido.put("total", total);
        pedido.put("estado", estado);
        pedido.put("imagenResId", imagenResId);
        pedido.put("fecha", new java.util.Date());

        pedidosRef.add(pedido)
                .addOnSuccessListener(documentReference -> {
                    Log.d("Firestore", "Pedido guardado con ID: " + documentReference.getId());
                    callback.onResult(true);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al guardar el pedido", e);
                    callback.onResult(false);
                });
    }

    // Método para guardar dirección del usuario (versión simplificada)
    public void guardarDireccion(String username, String nombre, String direccionCompleta, 
                                String ciudad, String estado, String codigoPostal, 
                                String referencias, String telefono, final CallbackBoolean callback) {
        CollectionReference direccionesRef = db.collection("direcciones");
        Map<String, Object> direccionData = new HashMap<>();
        direccionData.put("username", username);
        direccionData.put("nombre", nombre);
        direccionData.put("direccionCompleta", direccionCompleta);
        direccionData.put("ciudad", ciudad);
        direccionData.put("estado", estado);
        direccionData.put("codigoPostal", codigoPostal);
        direccionData.put("referencias", referencias);
        direccionData.put("telefono", telefono);
        direccionData.put("fechaCreacion", new java.util.Date());

        direccionesRef.add(direccionData)
                .addOnSuccessListener(documentReference -> callback.onResult(true))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    // Método para obtener pedidos pendientes de un usuario
    public void obtenerPedidosUsuario(String username, final CallbackPedidos callback) {
        Log.d("Firestore", "=== INICIANDO BÚSQUEDA DE PEDIDOS ===");
        Log.d("Firestore", "Buscando pedidos PENDIENTES para usuario: '" + username + "'");
        Log.d("Firestore", "Colección pedidosRef: " + pedidosRef.getPath());

        pedidosRef.whereEqualTo("username", username)
                .whereEqualTo("estado", "pendiente")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    java.util.List<java.util.Map<String, Object>> pedidos = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : querySnapshot) {
                        java.util.Map<String, Object> pedido = doc.getData();
                        pedido.put("id", doc.getId());
                        pedidos.add(pedido);
                    }
                    callback.onResult(pedidos);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al obtener pedidos", e);
                    callback.onResult(new java.util.ArrayList<>());
                });
    }

    // Método para actualizar la cantidad y total de un pedido existente
    public void actualizarCantidadPedido(String pedidoId, String nombreProducto, int nuevaCantidad, double precioUnitario, final CallbackBoolean callback) {
        pedidosRef.document(pedidoId)
                .update("productos", nuevaCantidad + " x " + nombreProducto,
                       "total", nuevaCantidad * precioUnitario)
                .addOnSuccessListener(aVoid -> {
                    Log.d("Firestore", "Cantidad actualizada para pedido: " + pedidoId);
                    callback.onResult(true);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al actualizar cantidad", e);
                    callback.onResult(false);
                });
    }

    // Método para eliminar un pedido por su ID
    public void eliminarPedido(String pedidoId, final CallbackBoolean callback) {
        pedidosRef.document(pedidoId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d("Firestore", "Pedido eliminado: " + pedidoId);
                    callback.onResult(true);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al eliminar pedido", e);
                    callback.onResult(false);
                });
    }

    // Método para eliminar todos los pedidos pendientes de un usuario
    public void eliminarTodosPedidosPendientes(String username, final CallbackBoolean callback) {
        pedidosRef.whereEqualTo("username", username)
                .whereEqualTo("estado", "pendiente")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        callback.onResult(true);
                        return;
                    }
                    int totalPedidos = querySnapshot.size();
                    final int[] procesados = {0};
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : querySnapshot) {
                        doc.getReference().delete()
                                .addOnSuccessListener(aVoid -> {
                                    procesados[0]++;
                                    if (procesados[0] == totalPedidos) {
                                        Log.d("Firestore", "Todos los pedidos eliminados");
                                        callback.onResult(true);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Log.e("Firestore", "Error al eliminar pedido", e);
                                    callback.onResult(false);
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al obtener pedidos", e);
                    callback.onResult(false);
                });
    }

    // Método para obtener direcciones del usuario
    public void obtenerDirecciones(String username, final CallbackDirecciones callback) {
        CollectionReference direccionesRef = db.collection("direcciones");

        direccionesRef.whereEqualTo("username", username)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                java.util.List<java.util.Map<String, Object>> direcciones = new java.util.ArrayList<>();
                for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    java.util.Map<String, Object> data = doc.getData();
                    data.put("id", doc.getId());
                    direcciones.add(data);
                }
                callback.onResult(direcciones);
            })
            .addOnFailureListener(e -> {
                Log.e("Firestore", "Error al obtener direcciones", e);
                callback.onResult(new java.util.ArrayList<>());
            });
    }

    // Método para obtener todos los pedidos del usuario (pendientes + entregados)
    public void obtenerTodosPedidosUsuario(String username, final CallbackPedidos callback) {
        pedidosRef.whereEqualTo("username", username)
                .orderBy("fecha", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    java.util.List<java.util.Map<String, Object>> pedidos = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : querySnapshot) {
                        java.util.Map<String, Object> pedido = doc.getData();
                        pedido.put("id", doc.getId());
                        pedidos.add(pedido);
                    }
                    callback.onResult(pedidos);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al obtener todos los pedidos", e);
                    callback.onResult(new java.util.ArrayList<>());
                });
    }

    // Método para obtener perfil de usuario desde la colección 'registro'
    public void obtenerPerfilUsuario(String username, final CallbackPerfil callback) {
        registroRef.document(username)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        java.util.Map<String, Object> data = doc.getData();
                        callback.onResult(data);
                    } else {
                        callback.onResult(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error al obtener perfil", e);
                    callback.onResult(null);
                });
    }

    public interface CallbackBoolean {
        void onResult(boolean exists);
    }

    public interface CallbackPedidos {
        void onResult(java.util.List<java.util.Map<String, Object>> pedidos);
    }

    public interface CallbackDirecciones {
        void onResult(java.util.List<java.util.Map<String, Object>> direcciones);
    }

    public interface CallbackPerfil {
        void onResult(java.util.Map<String, Object> perfil);
    }
}