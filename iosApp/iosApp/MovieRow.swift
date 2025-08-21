import SwiftUI
import Shared

struct MovieRow: View {
    var movie: Movie

    var body: some View {
        HStack(alignment: VerticalAlignment.top) {
            ImageView(imageUrl: movie.poster, size: 80)
            Spacer()
            VStack(alignment: .leading, spacing: 10.0) {
                Text("\(movie.name)").font(.system(size: 18)).bold()
                Text("Vote: \(String(format: "%.1f", movie.vote))").foregroundColor(voteColor)
                Text("Release: \(movie.year)")
                Text("\(onlyOverView)").lineLimit(3).font(.system(size: 12)).italic()
            }
            Spacer()
        }
    }
}

extension MovieRow {
    private var launchColor: Color {
        return Color.green
    }
    
    private var voteColor: Color {
        var vote = movie.vote
        if (vote < 2) {
            return Color.gray
        } else if (vote <= 5) {
            return Color.orange
        } else {
            return Color.green
        }
    }

    private var onlyOverView: String {
        return movie.overview
    }
}
