interface Handler {
    fun handle(request: HttpRequest): HttpResponse
}
