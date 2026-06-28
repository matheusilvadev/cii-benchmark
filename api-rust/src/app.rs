use axum::{Router, routing::get};
use color_eyre::eyre::Ok;
use tokio::net::TcpListener;
use tracing::info;
use tracing_subscriber::{Layer, fmt::format::FmtSpan, layer::SubscriberExt, util::SubscriberInitExt};

use crate::models::Assets;
pub struct App;

impl App {
    pub async  fn start() -> color_eyre::Result<()> {
        let layer = tracing_subscriber::fmt::layer()
        .with_span_events(FmtSpan::NEW)
        .boxed();

        tracing_subscriber::registry().with(layer).init();

        let listener = TcpListener::bind("0.0.0.0:3000").await?;
        let router = Router::new().route("/", get(list_assets));
    
        info!("Server running on http://0.0.0.0:3000");

        axum::serve(listener, router).await?;

        Ok(())
    }
}

#[axum::debug_handler]
async fn list_assets() -> Vec<Assets> {
    todo!()
}