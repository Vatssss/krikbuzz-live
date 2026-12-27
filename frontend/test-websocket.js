import WebSocket from "ws";

const url = process.argv[2] ||
    "ws://localhost:8080/ws?matchId=demo&since=0";

const ws = new WebSocket(url);

let lastSeq = 0;

ws.on("open", () => {
    console.log("Connected to Krikbuzz Live");
});

ws.on("message", (raw) => {
    const ball = JSON.parse(raw.toString());

    console.log(
        `Type: ${ball.type} | Seq: ${ball.seq} | ` +
        `Innings: ${ball.innings} | Over: ${ball.overNumber}.${ball.ballNumber} | ` +
        `Runs: ${ball.runs} | Wicket: ${ball.wicket}`
    );

    if (ball.type !== "ball") {
        console.error("Unexpected event type");
    }

    if (ball.seq <= lastSeq) {
        console.error("Sequence is not increasing");
    }

    lastSeq = ball.seq;
});

ws.on("error", (error) => {
    console.error("WebSocket error:", error.message);
});

ws.on("close", () => {
    console.log("Disconnected");
});