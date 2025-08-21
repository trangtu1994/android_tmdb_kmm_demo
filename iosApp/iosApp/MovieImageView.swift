//
//  Untitled.swift
//  iosApp
//

import SwiftUI

struct ImageView: View {
    let imageUrl : String // Example URL
    let size : CGFloat
    var body: some View {
        AsyncImage(url: URL(string: imageUrl)!) { phase in
            switch phase {
            case .empty:
                // Display a loading indicator while the image is being fetched
                ProgressView("Loading image...")
            case .success(let image):
                // Display the loaded image
                image
                    .resizable()
                    .aspectRatio(contentMode: .fill)
            case .failure(let error):
                VStack {
                    Image(systemName: "exclamationmark.triangle.fill")
                        .foregroundColor(.red)
                    Text("Failed to load image: \(error.localizedDescription)")
                }
            @unknown default:
                // Fallback for future cases
                EmptyView()
            }
        }
        .frame(width: size, height: size, alignment: .top)
    }
}
