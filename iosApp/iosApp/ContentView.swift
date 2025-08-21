import SwiftUI
import Shared

struct ContentView: View {
    @ObservedObject private(set) var viewModel: ViewModel

    var body: some View {
        NavigationView {
            listView()
            .navigationBarTitle("Trending Movies")
            .navigationBarItems(trailing:
                Button("Reload") {
                    self.viewModel.reload(reload: true)
            })
        }
    }

    private func listView() -> AnyView {
        switch viewModel.launches {
        case .loading:
            return AnyView(Text("Loading...").multilineTextAlignment(.center))
        case .resultMovies(let movies):
            return AnyView(
                List(movies) { movie in
                    MovieRow(movie:movie).onTapGesture {
                        viewModel.fetchMovie(byId: Int64(movie.id))
                    }
                }
            )

        case .error(let description):
            return AnyView(Text(description).multilineTextAlignment(.center))
        }
    }
}

extension ContentView {
    enum LoadableLaunches {
        case loading
        case resultMovies([Movie])
        case error(String)
    }

    @MainActor
    class ViewModel: ObservableObject {
        @Published var launches = LoadableLaunches.loading
        
        let helper: KoinHelper = KoinHelper()

        init() {
            self.getMovies(reload:false)
        }


        func fetchMovie(byId: Int64) {
            Task {
                do {
                    try await helper.getMovieById(id: Int64(byId))
                } catch {
                }
            }
        }

        func getMovies(reload: Bool) {
            Task {
                do {
                    self.launches = .loading
                    try await helper.doInitSdkConfiguration()
                    let movies = try await helper.getMovies(force: false)
                    self.launches = .resultMovies(movies)
                } catch {
                    self.launches = .error(error.localizedDescription)
                }
            }
        }

        func reload(reload: Bool) {
            Task {
                do {
                    self.launches = .loading
                    let movies = try await helper.getMovies(force: reload)
                    self.launches = .resultMovies(movies)
                } catch {
                    self.launches = .error(error.localizedDescription)
                }
            }
        }

    }
}

extension Movie: Identifiable {}

