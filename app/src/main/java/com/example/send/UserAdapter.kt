//package com.example.send
//
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.TextView
//import androidx.recyclerview.widget.RecyclerView
//
//class UserAdapter(private val items: List<UserData>) :
//    RecyclerView.Adapter<UserAdapter.ViewHolder>() {
//
//    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
//        val name: TextView = view.findViewById(R.id.txtName)
//        val email: TextView = view.findViewById(R.id.txtEmail)
//        val phone: TextView = view.findViewById(R.id.txtPhone)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_user, parent, false)
//        return ViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        val user = items[position]
//        holder.name.text = user.name
//        holder.email.text = user.email
//        holder.phone.text = user.phone
//    }
//
//    override fun getItemCount(): Int = items.size
//}
