package work.duolucky.simplewords.android

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import work.duolucky.simplewords.android.databinding.RowTextBinding

class TextAdapter(
    private val list: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<TextAdapter.TextViewHolder>(){
    class TextViewHolder(
        binding: RowTextBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        val textView = binding.rowTextText
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TextViewHolder {
        val binding = RowTextBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TextViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TextViewHolder, position: Int) {
        holder.textView.text = list[position]

        holder.itemView.setOnClickListener {
            onClick(list[position])
        }
    }

    override fun getItemCount(): Int = list.size
}