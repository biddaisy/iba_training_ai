@call env.cmd
curl -X POST "https://api.deepseek.com/v1/chat/completions" ^
  -H "Authorization: Bearer %DEEPSEEK_API_KEY%" ^
  -H "Content-Type: application/json" ^
   --data-binary "@hello.payload.json" | jq 

@REM    --data-binary "@hello.payload.json" > hello.response.json
