


// Call the dataTables jQuery plugin
var firestore = firebase.firestore();
var database = firebase.database();
const messaging = firebase.messaging();

var tableData = document.getElementById('tableData');
var paginationindex = 0;
var tempcollection = [];
var orginalcollection = [];
var pagestatus = 0;
var lastVisible = null;// Base query
// Base query
var UsersQuery = firebase.firestore().collection("Userinfo").orderBy("date", "desc");



function getAllUsers() {

    paginationindex = 0;
    tempcollection = [];
    orginalcollection = [];
    pagestatus = 0;
    lastVisible = null;
    $("#tableData").html('');
    UsersQuery.limit(10).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.docs.length - 1];
        querySnapshot.forEach((doc) => {
            tempcollection.push({
                id: doc.id,
                ...doc.data()
            });

            $("#tableData").append(`
                <tr id="${doc.id}" onclick="showprofile(this.id)">
                    <th style="cursor:pointer"><a id="${doc.id}" onclick="showprofile(this.id)">${moment(doc.data().date.toDate()).format("DD/MM/YYYY")}</a> </th>
                    <th>${doc.data().userName}</th>
                    <th>${doc.data().userType}</th>
                    <th>${doc.data().district}</th>
                    <th>${doc.data().tahsil}</th>
                    <th>${doc.data().village}</th>
                    <th>${doc.data().userContact}</th>
                </tr>
            `);
        });
    }).then(() => {
        orginalcollection[pagestatus] = tempcollection;

        if (orginalcollection.length <= 0) {
            document.getElementById('UserListTable').style.display = "none";
            document.getElementById('NoProduct').style.display = "flex";
            document.getElementById('previous').classList.add('d-none');
            document.getElementById('next').classList.add('d-none');
        } else {
            document.getElementById('UserListTable').style.display = "block";
            document.getElementById('NoProduct').style.display = "none";
            document.getElementById('previous').classList.remove('d-none');
            document.getElementById('next').classList.remove('d-none');
        }
    })
}
getAllUsers();



var NextBt = document.getElementById("next");
var PrevBt = document.getElementById("previous");

var pagestatus = 0
var paginationindex = 0
function nextPage() {
    tempcollection = [];

    console.log(pagestatus)

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;

        UsersQuery.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                querySnap = querySnapshot.size
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available")
                }
                else {
                    tableData.innerHTML = '';
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempcollection.push({
                            id: doc.id,
                            ...doc.data()
                        });

                        $("#tableData").append(`
                            <tr id="${doc.id}" onclick="showprofile(this.id)">
                                <th style="cursor:pointer"><a id="${doc.id}" onclick="showprofile(this.id)">${moment(doc.data().date.toDate()).format("DD/MM/YYYY")}</a> </th>
                                <th>${doc.data().userName}</th>
                                <th>${doc.data().userType}</th>
                                <th>${doc.data().district}</th>
                                <th>${doc.data().tahsil}</th>
                                <th>${doc.data().village}</th>
                                <th>${doc.data().userContact}</th>
                            </tr>
                        `);
                    });
                    orginalcollection[pagestatus] = tempcollection;

                }
            })
        console.log(pagestatus)

    }
    else {
        if (orginalcollection.length - 1 !== pagestatus) {
            tableData.innerHTML = '';
            orginalcollection[pagestatus + 1].forEach((data) => {
                $("#tableData").append(`
                    <tr id="${data.id}" onclick="showprofile(this.id)">
                        <th style="cursor:pointer"><a id="${data.id}" onclick="showprofile(this.id)">${moment(data.date.toDate()).format("DD/MM/YYYY")}</a> </th>
                        <th>${data.userName}</th>
                        <th>${data.userType}</th>
                        <th>${data.district}</th>
                        <th>${data.tahsil}</th>
                        <th>${data.village}</th>
                        <th>${data.userContact}</th>
                    </tr>
                `);
            })
            pagestatus++;
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(pagestatus)


    }
    PrevBt.disabled = false;
}

function previousPage() {
    console.log(pagestatus)
    NextBt.disabled = false;
    if (pagestatus > 0) {
        tableData.innerHTML = '';
        pagestatus--;
        orginalcollection[pagestatus].forEach((data) => {
            $("#tableData").append(`
                <tr id="${data.id}" onclick="showprofile(this.id)">
                    <th style="cursor:pointer"><a id="${data.id}" onclick="showprofile(this.id)">${moment(data.date.toDate()).format("DD/MM/YYYY")}</a> </th>
                    <th>${data.userName}</th>
                    <th>${data.userType}</th>
                    <th>${data.district}</th>
                    <th>${data.tahsil}</th>
                    <th>${data.village}</th>
                    <th>${data.userContact}</th>
                </tr>
            `);
        })

        if (orginalcollection.length === 1 && pagestatus === 0) {
            NextBt.disabled = true;
        } else {
            NextBt.disabled = false;
        }
    }

    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }
    console.log(pagestatus)

};


var FILTERS = {
    userType: '',
    district: '',
    tahsil: '',
    village: '',
    keywords: '',
    cropMainCat: '',
    crop: '',
    startDate: '',
    endDate: '',
};


$(function () {
    $('#datepicker_from').datepicker({ format: 'dd/mm/yyyy' })
    $('#datepicker_to').datepicker({ format: 'dd/mm/yyyy' })
});

var datepicker_from = document.getElementById('datepicker_from');
var datepicker_to = document.getElementById('datepicker_to');
var dropdown_coins = document.getElementById('dropdown_coins');
var District_Drop_Down = document.getElementById('District_Drop_Down');
var Tahasil = document.getElementById('Tahasil');
var village = document.getElementById('village');
var User_Peka_filter = document.getElementById('User_Peka_filter');
var User_Peka_Sub_filter = document.getElementById('User_Peka_Sub_filter');
var User_Proffesion = document.getElementById('User_Proffesion');

function OpenFilter(params) {
    $('#FilterModal').modal();
}

var proffesionMenu = ["शेतकरी", "शेतमाल व्यापारी", "शेती निगडीत व्यवसाय", "थेट ग्राहक (नोकरदार वगैरे)"];
var Vibhag_List = [];
var District_List = [];
var Tahsil_List = [];
var Village_List = [];
var Category_List = [];
var SubCategory_List = [];

var Selected_Vibhag = '';
var Selected_District = '';
var Selected_Taluka = '';
var Selected_Village = '';
var Selected_Category = '';
var Selected_Crop = '';
var Selected_Prof = '';




var RenderDistricts = firebase.firestore().collection("SaatBara");


$('#datepicker_from').on('change', function () {
    FILTERS.startDate = $(this)[0].value;
});

$('#datepicker_to').on('change', function () {
    FILTERS.endDate = $(this)[0].value;
});


(() => {

    const proff = []
    proffesionMenu.forEach((data) => {
        proff.push(`<input type="button" class="dropdown-item" type="button" value="${data}"/>`)
    })
    $('#Profession_menuItems').append(proff.join(""))
    $('#Profession_menuItems').on('click', '.dropdown-item', function (e) {
        document.getElementById('User_Proffesion').innerText = `${e.target.value}`;
        $("#User_Proffesion").dropdown('toggle');
        Selected_Prof = e.target.value;
        FILTERS.userType = e.target.value;
    })
    $('#searchCoin6').on('input', function (e) {
        const searchTerm = e.target.value;
        const filteredUserTypes = proffesionMenu.filter((type) =>
            type.includes(searchTerm)
        );
        const filteredContents = filteredUserTypes.map(
            (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
        );
        $('#Profession_menuItems').html(filteredContents.join(''));
    });

})()

RenderVibhag()
function RenderVibhag() {

    firebase.firestore().collection("SaatBara").orderBy('no', 'asc').get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            Vibhag_List.push({
                id: doc.id,
                name: doc.data().name
            });
        });
    }).then(() => {
        const vibhags = []
        Vibhag_List.forEach((data) => {
            vibhags.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
        })
        $('#menuItems').append(vibhags.join(""))
        $('#menuItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdown_coins').innerText = `${e.target.value}`;
            document.getElementById('District_Drop_Down').disabled = false;
            $("#dropdown_coins").dropdown('toggle');
            Selected_Vibhag = e.target.id;
            document.getElementById('Tahasil').disabled = true;
            FILTERS.district = '';
            FILTERS.tahsil = '';
            document.getElementById('village').disabled = true;
            FILTERS.village = '';
            document.getElementById('village').innerText = `गाव`;
            document.getElementById('District_Drop_Down').innerText = `जिल्हा`;
            Districts_(Selected_Vibhag);
        })
        $('#searchCoin').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = Vibhag_List.filter((type) =>
                type.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#menuItems').html(filteredContents.join(''));
        });
    })


}


function Districts_(vibhag) {

    if (vibhag) {
        firebase.firestore().collection("SaatBara").doc(vibhag).collection('District').get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                District_List.push({
                    id: doc.id,
                    name: doc.data().name
                });
            })
        }).then(() => {
            const districts = []
            District_List.forEach((data) => {
                districts.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-dist').append(districts.join(""))
            $('#menuItems-dist').on('click', '.dropdown-item', function (e) {
                document.getElementById('District_Drop_Down').innerText = `${e.target.value}`;
                document.getElementById('Tahasil').disabled = false;
                $("#dropdown_coins").dropdown('toggle');

                document.getElementById('village').disabled = true;
                FILTERS.tahsil = '';
                document.getElementById('Tahasil').innerText = `तालुका`;
                FILTERS.district = e.target.value;;
                Selected_District = e.target.id;
                Talukas_(Selected_District);

            })
            $('#searchCoin1').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = District_List.filter((type) =>
                    type.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
                );
                $('#menuItems-dist').html(filteredContents.join(''));
            });
        })
    }

}

function Talukas_(district) {
    if (district) {
        firebase.firestore().collection("SaatBara").doc(Selected_Vibhag).collection('District').doc(Selected_District).collection('Talukas').get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                Tahsil_List.push({
                    id: doc.id,
                    name: doc.data().dtname
                });
            })
        }).then(() => {
            const talukas = []
            Tahsil_List.forEach((data) => {
                talukas.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-Taluka').append(talukas.join(""))
            $('#menuItems-Taluka').on('click', '.dropdown-item', function (e) {
                document.getElementById('Tahasil').innerText = `${e.target.value}`;
                document.getElementById('village').disabled = false;
                $("#Tahasil").dropdown('toggle');
                FILTERS.village = '';
                document.getElementById('village').innerText = `गाव`;
                FILTERS.tahsil = e.target.value;
                Selected_Taluka = e.target.id;
                Villages_(Selected_Taluka);

            })
            $('#searchCoin2').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = Tahsil_List.filter((type) =>
                    type.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
                );
                $('#menuItems-Taluka').html(filteredContents.join(''));
            });
        })
    }
}

function Villages_(taluka) {
    if (Selected_Taluka) {

        firebase.firestore().collection("SaatBara").doc(Selected_Vibhag).collection('District').doc(Selected_District).collection('Talukas').doc(Selected_Taluka).collection('Villages').get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                Village_List.push({
                    id: doc.id,
                    name: doc.data().village_name
                });
            })
        }).then(() => {
            const village = []
            Village_List.forEach((data) => {
                village.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-village').append(village.join(""))
            $('#menuItems-village').on('click', '.dropdown-item', function (e) {
                document.getElementById('village').innerText = `${e.target.value}`;
                $("#village").dropdown('toggle');
                FILTERS.village = e.target.value;
                Selected_Village = e.target.id;
            })
            $('#searchCoin3').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = Village_List.filter((type) =>
                    type.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
                );
                $('#menuItems-village').html(filteredContents.join(''));
            });
        })
    }
}

renderCategory()
function renderCategory() {
    firebase.firestore().collection('ShetiPik').orderBy('catSno', 'asc').get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            Category_List.push({
                id: doc.id,
                name: doc.data().mainCatName
            })
        })
    }).then(() => {

        const categories = []
        Category_List.forEach((data) => {
            categories.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
        })
        $('#menuItems-MainCatgory').append(categories.join(""))
        $('#menuItems-MainCatgory').on('click', '.dropdown-item', function (e) {
            document.getElementById('User_Peka_filter').innerText = `${e.target.value}`;
            document.getElementById('User_Peka_Sub_filter').disabled = false;
            $("#User_Peka_filter").dropdown('toggle');
            FILTERS.cropMainCat = e.target.value;
            document.getElementById('User_Peka_Sub_filter').innerText = `पीक`;
            FILTERS.crop = '';
            Selected_Category = e.target.id;
            renerSubCatDetails(Selected_Category);
        })
        $('#searchCoin4').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = Category_List.filter((type) =>
                type.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#menuItems-MainCatgory').html(filteredContents.join(''));
        });
    })
}

function renerSubCatDetails(category) {

    firebase.firestore().collection('ShetiPik').doc(category).collection('SubCat').orderBy('sno', 'asc').get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            SubCategory_List.push({
                id: doc.id,
                name: doc.data().pikName
            })
        })
    }).then(() => {

        const subcat = []
        SubCategory_List.forEach((data) => {
            subcat.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
        })
        $('#menuItems-pika').append(subcat.join(""))
        $('#menuItems-pika').on('click', '.dropdown-item', function (e) {
            document.getElementById('User_Peka_Sub_filter').innerText = `${e.target.value}`;

            $("#User_Peka_Sub_filter").dropdown('toggle');
            FILTERS.crop = e.target.value;
            Selected_Crop = e.target.id;
        })
        $('#searchCoin5').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = SubCategory_List.filter((type) =>
                type.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#menuItems-pika').html(filteredContents.join(''));
        });
    })
}


// firebase.firestore().collection('Sheti').where('cropMainCat', '==', 'नगदी पिके').where('crop', '==', 'ऊस').get().then((querySnapshot) => {
//     querySnapshot.forEach((doc) => {
//         console.log(doc.data().userId);
//     })
// })

var FIREBASESHETI = firebase.firestore().collection('Sheti');
function ApplyFilter() {
    UsersQuery = firebase.firestore().collection("Userinfo").orderBy('date', 'desc');
    document.getElementById('ResetFilterInModal').style.display = 'block';
    $("#scroll-filter-tags").html('');
    Object.keys(FILTERS).forEach((key) => {
        if (FILTERS[key] !== '') {
            if (key === 'keywords') {
                if (FILTERS[key] !== ('' || ' ')) {
                    UsersQuery = UsersQuery.where("keywords", "array-contains", FILTERS[key]);
                } else {
                    UsersQuery = UsersQuery;
                }
            } else if (key === 'cropMainCat' || key === 'crop') {
                FIREBASESHETI = FIREBASESHETI.where(key, '==', FILTERS[key]);
                console.log(key);
                var filterSethi = [];
                FIREBASESHETI.limit(10).get().then((compareSheti) => {
                    compareSheti.forEach((sheti) => {
                        filterSethi.push({ id: sheti.data().userId, crop: sheti.data().district, cat: sheti.data().cropMainCat })
                    });
                    console.log(filterSethi);
                })

            } else if (key === 'startDate' || key === 'endDate') {
                const dateStr = FILTERS[key];
                if (moment(dateStr, 'DD/MM/YYYY').isValid()) {
                    const timestamp = firebase.firestore.Timestamp.fromDate(moment(dateStr, 'DD/MM/YYYY').toDate());
                    if (key === 'startDate') {
                        UsersQuery = UsersQuery.where('date', '>=', timestamp);
                    } else {
                        UsersQuery = UsersQuery.where('date', '<=', timestamp);
                    }
                }
            } else {
                console.log(key)
                UsersQuery = UsersQuery.where(key, '==', FILTERS[key]);
            }
            $("#scroll-filter-tags").append(`
                <div class="btn-group m-1" role="group" id="KEY-${key}">
                    <button type="button" class="btn btn-success btn-sm border-0 shadow-sm">${key}</button>
                    <button type="button" class="btn btn-danger btn-sm border-0 shadow-sm" onclick="clickRemoveFilter('${key}')">
                        <i class="fa-solid fa-xmark fa-sm p-1"></i>
                    </button>
                </div>
            `);
        }
    });

    handleToFilter();
}

function clickRemoveFilter(key) {


    var datepicker_from = document.getElementById('datepicker_from');
    var datepicker_to = document.getElementById('datepicker_to');
    var dropdown_coins = document.getElementById('dropdown_coins');
    var District_Drop_Down = document.getElementById('District_Drop_Down');
    var Tahasil = document.getElementById('Tahasil');
    var village = document.getElementById('village');
    var User_Peka_filter = document.getElementById('User_Peka_filter');
    var User_Peka_Sub_filter = document.getElementById('User_Peka_Sub_filter');
    var User_Proffesion = document.getElementById('User_Proffesion');


    const dependencies = {
        'startDate': ['startDate', 'endDate'],
        'endDate': ['startDate', 'endDate'],
        'district': ['district', 'tahsil', 'village'],
        'tahsil': ['tahsil', 'village'],
        'cropMainCat': ['cropMainCat', 'crop']
    };

    (dependencies[key] || [key]).forEach((k) => {
        if (k === 'keywords') {
            document.getElementById('searchUserValue').value = '';
        }
        const element = document.getElementById(`KEY-${k}`);
        if (element) {
            element.remove();
        }

        if (k == 'startDate' || k == "endDate") {
            datepicker_from.value = '';
            datepicker_to.value = '';
        }
        if (k == 'cropMainCat') {
            User_Peka_filter.innerText = 'पीक Category';
            User_Peka_Sub_filter.innerText = 'पीक';
            User_Peka_Sub_filter.disabled = true;
        }
        if (k === 'crop') {
            User_Peka_Sub_filter.innerText = 'पीक';
        }

        if (k === 'district') {
            District_Drop_Down.innerText = 'जिल्हा';
            Tahasil.innerText = 'तालुका';
            Tahasil.disabled = true;
            village.innerText = 'गाव';
            village.disabled = true;
        }
        if (k === 'tahsil') {
            Tahasil.innerText = 'तालुका';
            village.innerText = 'गाव';
            village.disabled = true;
        }
        if (k === 'village') {
            village.innerText = 'गाव';
        }

        if (k === 'userType') {
            User_Proffesion.innerText = 'Proffesion';
        }

        FILTERS[k] = '';
    });

    ApplyFilter();
}

async function handleToFilter() {
    try {
        paginationindex = 0;
        tempcollection = [];
        orginalcollection = [];
        pagestatus = 0;
        lastVisible = null;
        $("#tableData").html('');
        console.log("Rendering...");

        if (FILTERS.cropMainCat || FILTERS.crop) {
            console.log(FILTERS.cropMainCat, FILTERS.crop)
            FIREBASESHETI.get().then((compareSheti) => {
                compareSheti.forEach((shetiDoc) => {
                    UsersQuery.where('userID', '==', shetiDoc.data().userId).limit(10).get().then((querySnapshot) => {
                        lastVisible = querySnapshot.docs[querySnapshot.docs.length - 1];
                        querySnapshot.forEach((doc) => {

                            tempcollection.push({
                                id: doc.id,
                                ...doc.data()
                            });

                            $("#tableData").append(`
                                <tr id="${doc.id}" onclick="showprofile(this.id)">
                                    <th style="cursor:pointer"><a id="${doc.id}" onclick="showprofile(this.id)">${moment(doc.data().date.toDate()).format("DD/MM/YYYY")}</a> </th>
                                    <th>${doc.data().userName}</th>
                                    <th>${doc.data().userType}</th>
                                    <th>${doc.data().district}</th>
                                    <th>${doc.data().tahsil}</th>
                                    <th>${doc.data().village}</th>
                                    <th>${doc.data().userContact}</th>
                                </tr>
                            `);
                        })
                    });
                })
            })
        } else {
            const querySnapshot = await UsersQuery.limit(10).get();
            lastVisible = querySnapshot.docs[querySnapshot.docs.length - 1];

            for (const doc of querySnapshot.docs) {
                tempcollection.push({
                    id: doc.id,
                    ...doc.data()
                });

                $("#tableData").append(`
                    <tr id="${doc.id}" onclick="showprofile(this.id)">
                        <th style="cursor:pointer"><a id="${doc.id}" onclick="showprofile(this.id)">${moment(doc.data().date.toDate()).format("DD/MM/YYYY")}</a> </th>
                        <th>${doc.data().userName}</th>
                        <th>${doc.data().userType}</th>
                        <th>${doc.data().district}</th>
                        <th>${doc.data().tahsil}</th>
                        <th>${doc.data().village}</th>
                        <th>${doc.data().userContact}</th>
                    </tr>
                `);
            }
        }


        // Handle UI display based on orginalcollection length
        handleUIDisplay();

    } catch (error) {
        console.error('Error:', error);
    }
}



function handleUIDisplay() {
    orginalcollection[pagestatus] = tempcollection;

    if (orginalcollection.length <= 0) {
        document.getElementById('UserListTable').style.display = "none";
        document.getElementById('NoProduct').style.display = "flex";
        document.getElementById('previous').classList.add('d-none');
        document.getElementById('next').classList.add('d-none');
    } else {
        document.getElementById('UserListTable').style.display = "block";
        document.getElementById('NoProduct').style.display = "none";
        document.getElementById('previous').classList.remove('d-none');
        document.getElementById('next').classList.remove('d-none');
    }
}



$("#searchUserValue").on("keyup", function (event) {
    if (event.keyCode === 13) {
        searchFilterUser()
    }
})

function ResetFilterSearch(value) {
    FILTERS.keywords = value.toLowerCase();
    ApplyFilter()

}

function searchFilterUser() {
    UsersQuery = firebase.firestore().collection("Userinfo").orderBy('date', 'asc');
    var inputValue = document.getElementById("searchUserValue"); // input field from html file
    orginalcollection = []
    tempcollection = [];
    FILTERS.keywords = inputValue.value.toLowerCase();
    ApplyFilter()
}

function ResetFilter() {
    var datepicker_from = document.getElementById('datepicker_from');
    var datepicker_to = document.getElementById('datepicker_to');
    var dropdown_coins = document.getElementById('dropdown_coins');
    var District_Drop_Down = document.getElementById('District_Drop_Down');
    var Tahasil = document.getElementById('Tahasil');
    var village = document.getElementById('village');
    var User_Peka_filter = document.getElementById('User_Peka_filter');
    var User_Peka_Sub_filter = document.getElementById('User_Peka_Sub_filter');
    var User_Proffesion = document.getElementById('User_Proffesion');
    document.getElementById("searchUserValue").value = '';
    datepicker_from.value = '';
    datepicker_to.value = '';
    dropdown_coins.innerText = 'विभाग';
    District_Drop_Down.innerText = 'जिल्हा';
    Tahasil.innerText = 'तालुका';
    village.innerText = 'गाव';
    User_Peka_filter.innerText = 'पीक Category';
    User_Peka_Sub_filter.innerText = 'पीक';
    User_Proffesion.innerText = 'Proffesion';
    $("#scroll-filter-tags").html('');
    $("#FilterModal").modal('hide');
    FILTERS = {
        userType: '',
        district: '',
        tahsil: '',
        village: '',
        keywords: '',
        cropMainCat: '',
        crop: '',
        startDate: '',
        endDate: '',
    };
    UsersQuery = firestore.collection("Userinfo").orderBy("date", "desc");
    getAllUsers();
}


// async function ExportData() {
//     const usersQueryLimit = 10;
//     const Papa = window.Papa;
//     const workbook = new ExcelJS.Workbook();
//     const worksheet = workbook.addWorksheet('Data');

//     try {
//         const querySnapshot = await UsersQuery.limit(usersQueryLimit).get();

//         const dataRows = [];

//         querySnapshot.forEach((doc) => {
//             const data = doc.data();

//             // Convert "DOB" from a timestamp to normal date
//             if (data.date instanceof firebase.firestore.Timestamp) {
//                 data.date = data.date.toDate().toLocaleDateString();
//             }

//             // Optionally exclude certain fields from export
//             const excludedFields = ['shetiCount', 'age', 'userGender', 'signInMethod', 'userID', 'keywords', 'userProfilePic'];
//             excludedFields.forEach((field) => delete data[field]);

//             dataRows.push(data);
//         });

//         if (dataRows.length === 0) {
//             console.error('No data to export.');
//             return;
//         }

//         const headers = Object.keys(dataRows[0]);
//         worksheet.addRow(headers);

//         dataRows.forEach((rowData) => {
//             const row = headers.map((header) => {
//                 if (typeof rowData[header] === 'object' && rowData[header] !== null) {
//                     // Preserve the multilingual object as is
//                     return JSON.stringify(rowData[header]);
//                 } else {
//                     return rowData[header] || '';
//                 }
//             });
//             worksheet.addRow(row);
//         });

//         const csvData = await workbook.csv.writeBuffer();
//         const fileName = `Exported data.xlsx`;

//         // Use PapaParse to convert CSV data to Blob
//         const blob = new Blob([csvData], { type: 'text/csv;charset=utf-8;' });
//         const url = window.URL.createObjectURL(blob);
//         const a = document.createElement('a');
//         a.href = url;
//         a.download = fileName;
//         a.click();
//         window.URL.revokeObjectURL(url);
//     } catch (error) {
//         console.error('Error exporting data:', error);
//     }
// }



async function ExportData() {
    try {
        const ExcelJS = window.ExcelJS;

        const workbook = new ExcelJS.Workbook();
        const worksheet = workbook.addWorksheet('Data');

        document.getElementById('GenerateReport').innerHTML = `<i class="fas fa-spinner fa-spin fa-sm"></i> Generating Report...`;

        // Get each row data
        let rows = document.getElementsByTagName('tr');
        let dataRows = [];

        for (let i = 0; i < rows.length; i++) {
            let cols = rows[i].querySelectorAll('td,th');
            let rowData = [];

            for (let j = 0; j < cols.length; j++) {
                rowData.push(cols[j].innerText);
            }

            dataRows.push(rowData);
        }

        if (dataRows.length === 0) {
            console.error('No data to export.');
            return;
        }

        // Assuming the first row contains headers
        const headers = dataRows.shift(); // Remove and store the headers

        worksheet.addRow(headers); // Add headers to the worksheet

        // Add each row of data to the worksheet, skipping the header row
        dataRows.forEach((rowData, index) => {
            if (index !== 10 && index !== 11 && index !== 12) {
                worksheet.addRow(rowData);
            }
        });

        const fileName = `Exported Data.xlsx`;
        const buffer = await workbook.xlsx.writeBuffer();

        const blob = new Blob([buffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        a.click();

        document.getElementById('GenerateReport').innerHTML = `<i class="fas fa-download fa-sm text-white-50"></i> Generate Report`;

        window.URL.revokeObjectURL(url);
    } catch (error) {
        console.error('Error exporting data:', error);
    }
}


function showprofile(params) {
    console.log(params)
    localStorage.setItem('userDocId', params);
    console.log("UserdocID", localStorage.getItem('userDocId'));

    window.location.href = "../userProfile.html";

}
