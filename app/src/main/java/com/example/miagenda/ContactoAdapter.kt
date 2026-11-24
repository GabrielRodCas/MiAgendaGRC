package com.example.miagenda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.miagenda.R.*

class ContactoAdapter(
    private var listaContactos: List<Contacto>,
    private val onContactoClick: (Contacto) -> Unit, // Lambda para el clic normal (Llamar / Correo)
    private val onEditarClick: (Contacto) -> Unit,    // Lambda para el botón de los tres puntos (Editar)
    private val onContactoLongClick: (Contacto) -> Unit // Lambda para pulsación larga (Eliminar)
) : RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder>() {

    class ContactoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(id.tvNombre)
        val tvTelefono: TextView = view.findViewById(id.tvTelefono)
        val tvEmail: TextView = view.findViewById(id.tvEmail)
        val tvFavorito: TextView = view.findViewById(id.tvFavorito)
        val btnMenuOpciones: TextView = view.findViewById(id.btnMenuOpciones)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(layout.item_contacto, parent, false)
        return ContactoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {
        val contacto = listaContactos[position]
        holder.tvNombre.text = contacto.nombre
        holder.tvTelefono.text = contacto.telefono
        holder.tvEmail.text = if (contacto.email.isNullOrEmpty() || contacto.email == "Sin email") "Sin email" else contacto.email
        // Mostrar u ocultar estrella de favorito
        if (contacto.favorito) {
            holder.tvFavorito.visibility = View.VISIBLE
        } else {
            holder.tvFavorito.visibility = View.GONE
        }

        // 1. Clic normal en la tarjeta (Llamar o Correo)
        holder.itemView.setOnClickListener {
            onContactoClick(contacto)
        }

        // 2. Mantener pulsado en la tarjeta (Diálogo para eliminar)
        holder.itemView.setOnLongClickListener {
            onContactoLongClick(contacto)
            true
        }

        // 3. Clic en los tres puntos (Abre el PopupMenu solo para Editar)
        holder.btnMenuOpciones.setOnClickListener { view ->
            val popup = android.widget.PopupMenu(view.context, view)
            popup.menu.add("Editar contacto")

            popup.setOnMenuItemClickListener { item ->
                if (item.title == "Editar contacto") {
                    onEditarClick(contacto)
                    true
                } else {
                    false
                }
            }
            popup.show()
        }
    }

    override fun getItemCount(): Int = listaContactos.size

    // Método para actualizar los datos en caliente
    fun actualizarLista(nuevaLista: List<Contacto>) {
        listaContactos = nuevaLista
        notifyDataSetChanged() // Notifica al adapter que los datos han cambiado para repintar
    }
}