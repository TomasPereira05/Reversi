package pdm.proj.reversi.domain.user

interface DtoSerializer<Data, Dto> {
    fun serialize(data: Data): Dto
    fun deserialize(dto: Dto): Data
}